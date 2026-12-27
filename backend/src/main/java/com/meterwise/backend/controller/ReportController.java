package com.meterwise.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meterwise.backend.dto.response.CostEstimateResponse;
import com.meterwise.backend.entity.Lead;
import com.meterwise.backend.entity.SavedReport;
import com.meterwise.backend.repository.LeadRepository;
import com.meterwise.backend.repository.SavedReportRepository;
import com.meterwise.backend.service.TransactionalEmailService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Locale;

@RestController
@RequestMapping("/api/v1/reports")
@Validated
public class ReportController {
    private final SavedReportRepository reports;
    private final LeadRepository leads;
    private final ObjectMapper mapper;
    private final TransactionalEmailService emailService;
    private final SecureRandom random = new SecureRandom();
    public ReportController(SavedReportRepository reports, LeadRepository leads, ObjectMapper mapper, TransactionalEmailService emailService) { this.reports=reports; this.leads=leads; this.mapper=mapper; this.emailService=emailService; }

    @PostMapping
    public SaveResponse save(@Valid @RequestBody SaveRequest request) {
        try {
            byte[] id = new byte[24]; random.nextBytes(id);
            String publicId = Base64.getUrlEncoder().withoutPadding().encodeToString(id);
            String reportJson = mapper.writeValueAsString(request.report());
            if (reportJson.length() > 200_000) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Report is too large.");
            SavedReport report = reports.save(new SavedReport(publicId, reportJson));
            String status="NOT_REQUESTED", message="Report saved.";
            if (request.email() != null && !request.email().isBlank()) {
                String normalizedEmail=request.email().trim().toLowerCase(Locale.ROOT);
                String company=normalize(request.companyName()); String role=normalize(request.role()); String spend=normalize(request.spendBand());
                Lead lead=leads.save(new Lead(normalizedEmail,company,role,spend,request.contactConsent(),publicId));
                var delivery=emailService.sendSavedReport(lead.getEmail(),publicId,publicId);
                status=delivery.accepted()?"ACCEPTED":"FAILED";
                message=delivery.providerMessage();
            }
            return new SaveResponse(report.getPublicId(), status, message);
        } catch (ResponseStatusException ex) { throw ex; }
        catch (Exception ex) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save report."); }
    }

    private String normalize(String value) { return value == null || value.isBlank() ? null : value.trim(); }

    @GetMapping("/{publicId}")
    public PublicReport get(@PathVariable @Size(min=32,max=64) String publicId) {
        SavedReport report = reports.findByPublicId(publicId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found."));
        try { return new PublicReport(publicId, report.getCreatedAt().toString(), mapper.treeToValue(mapper.readTree(report.getReportJson()), CostEstimateResponse.class)); }
        catch (Exception ex) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Report unavailable."); }
    }

    public record SaveRequest(@NotNull CostEstimateResponse report, @Email @Size(max=254) String email, @Size(max=120) String companyName, @Size(max=80) String role, @Pattern(regexp="|UNDER_50|50_250|250_1000|OVER_1000") String spendBand, boolean contactConsent) {}
    public record SaveResponse(String publicId, String emailStatus, String message) {}
    public record PublicReport(String publicId, String createdAt, CostEstimateResponse report) {}
}
