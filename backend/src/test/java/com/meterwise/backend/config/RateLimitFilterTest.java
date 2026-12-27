package com.meterwise.backend.config;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RateLimitFilterTest {
    @Test void limitsOnlyConfiguredPostEndpointsPerRemoteAddress() throws Exception {
        RateLimitFilter filter=new RateLimitFilter(2,Duration.ofMinutes(1));
        FilterChain chain=mock(FilterChain.class);
        for(int i=0;i<3;i++){
            MockHttpServletRequest request=new MockHttpServletRequest("POST","/api/v1/workload-intake/interpret"); request.setRemoteAddr("192.0.2.10");
            MockHttpServletResponse response=new MockHttpServletResponse(); filter.doFilter(request,response,chain);
            if(i<2)assertEquals(200,response.getStatus()); else {assertEquals(429,response.getStatus());assertEquals("60",response.getHeader("Retry-After"));assertEquals("RATE_LIMITED",response.getContentAsString().contains("RATE_LIMITED")?"RATE_LIMITED":"");}
        }
        verify(chain,times(2)).doFilter(any(),any());
    }

    @Test void doesNotLimitPublicReadEndpoints() throws Exception {
        RateLimitFilter filter=new RateLimitFilter(1,Duration.ofMinutes(1));
        MockHttpServletRequest request=new MockHttpServletRequest("GET","/api/v1/reports/abcdefghijklmnopqrstuvwxyz123456");
        MockHttpServletResponse response=new MockHttpServletResponse();
        filter.doFilter(request,response,(req,res)->((jakarta.servlet.http.HttpServletResponse)res).setStatus(204));
        assertEquals(204,response.getStatus());
    }
}
