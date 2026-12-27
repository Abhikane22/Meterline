package com.meterwise.backend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.time.Clock;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/** Fixed-window per-IP limits for resource-consuming public POST endpoints. */
@Component
public class RateLimitFilter extends OncePerRequestFilter {
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();
    private final Clock clock = Clock.systemUTC();
    private final AtomicLong requestsSeen = new AtomicLong();
    private final int limit;
    private final long windowMillis;
    public RateLimitFilter(@Value("${meterline.rate-limit.requests:10}") int limit,
                           @Value("${meterline.rate-limit.window:PT1M}") java.time.Duration window) {
        this.limit=Math.max(1,limit); this.windowMillis=Math.max(1000,window.toMillis());
    }
    @Override protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) return true;
        String path=request.getRequestURI();
        return !path.equals("/api/v1/workload-intake/interpret") && !path.equals("/api/v1/reports");
    }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String ip=request.getRemoteAddr(); // Trust proxy headers only after an explicit trusted-proxy deployment is configured.
        String key=request.getRequestURI()+":"+ip; long now=clock.millis();
        Window window=windows.compute(key,(k,old)->old==null||now-old.startedAt>=windowMillis?new Window(now,new AtomicInteger()):old);
        int used=window.count.incrementAndGet(); int remaining=Math.max(0,limit-used); long reset=Math.max(1,(window.startedAt+windowMillis-now+999)/1000);
        if ((requestsSeen.incrementAndGet() & 255) == 0) windows.entrySet().removeIf(entry -> now-entry.getValue().startedAt>=windowMillis);
        response.setHeader("RateLimit-Limit",Integer.toString(limit)); response.setHeader("RateLimit-Remaining",Integer.toString(remaining)); response.setHeader("RateLimit-Reset",Long.toString(reset));
        if(used>limit){response.setStatus(429);response.setHeader("Retry-After",Long.toString(reset));response.setContentType(MediaType.APPLICATION_JSON_VALUE);response.getWriter().write("{\"code\":\"RATE_LIMITED\",\"message\":\"Too many requests. Please wait and try again.\"}");return;}
        chain.doFilter(request,response);
    }
    private record Window(long startedAt, AtomicInteger count) {}
}
