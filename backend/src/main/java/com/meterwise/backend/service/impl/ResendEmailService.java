package com.meterwise.backend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meterwise.backend.service.TransactionalEmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.List;
import java.util.Map;

@Service
public class ResendEmailService implements TransactionalEmailService {
    private final RestClient client;
    private final ObjectMapper mapper;
    private final String apiKey;
    private final String from;
    private final String appPublicUrl;
    public ResendEmailService(ObjectMapper mapper,
        @Value("${meterline.email.resend-api-key:}") String apiKey,
        @Value("${meterline.email.from:}") String from,
        @Value("${meterline.email.app-public-url:http://localhost:5173}") String appPublicUrl) {
        this.mapper=mapper; this.apiKey=apiKey; this.from=from; this.appPublicUrl=appPublicUrl.replaceAll("/$", "");
        this.client=RestClient.builder().baseUrl("https://api.resend.com").build();
    }
    @Override public DeliveryResult sendSavedReport(String recipient, String reportUrl, String idempotencyKey) {
        if (apiKey.isBlank() || from.isBlank()) return new DeliveryResult(false, "Email delivery is not configured.");
        String safeUrl = appPublicUrl + "/report/" + reportUrl;
        String html = "<div style=\"font-family:Arial,sans-serif;max-width:600px;margin:auto;color:#202938\"><h1 style=\"color:#6554d9\">Your Meterline cost report</h1><p>Your estimate is ready to revisit and share with your team.</p><p><a style=\"display:inline-block;padding:12px 18px;background:#6554d9;color:#fff;text-decoration:none;border-radius:6px\" href=\"" + safeUrl + "\">Open your report</a></p><p>This link is public to anyone who has it. The estimate is based on the assumptions and pricing snapshot shown in the report.</p></div>";
        String text = "Your Meterline cost report is ready. Open it here: " + safeUrl + "\nAnyone with this link can view the estimate.";
        try {
            Map<String,Object> body=Map.of("from",from,"to",List.of(recipient),"subject","Your Meterline cost report","html",html,"text",text);
            ResponseEntity<String> response=client.post().uri("/emails").header(HttpHeaders.AUTHORIZATION,"Bearer " + apiKey).header("Idempotency-Key",idempotencyKey).contentType(MediaType.APPLICATION_JSON).body(mapper.writeValueAsString(body)).retrieve().toEntity(String.class);
            if (response.getStatusCode().is2xxSuccessful()) return new DeliveryResult(true,"Email accepted by Resend.");
            return new DeliveryResult(false,"Email provider did not accept the message.");
        } catch (Exception ex) { return new DeliveryResult(false,"Email provider is temporarily unavailable."); }
    }
}
