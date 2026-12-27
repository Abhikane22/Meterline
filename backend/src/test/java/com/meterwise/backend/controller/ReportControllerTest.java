package com.meterwise.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meterwise.backend.dto.response.CostEstimateResponse;
import com.meterwise.backend.entity.SavedReport;
import com.meterwise.backend.repository.LeadRepository;
import com.meterwise.backend.repository.SavedReportRepository;
import com.meterwise.backend.service.TransactionalEmailService;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReportControllerTest {

    private final SavedReportRepository reports =
            mock(SavedReportRepository.class);

    private final LeadRepository leads =
            mock(LeadRepository.class);

    private final TransactionalEmailService emailService =
            mock(TransactionalEmailService.class);

    private final ReportController controller =
            new ReportController(reports, leads, new ObjectMapper(), emailService);

    private CostEstimateResponse estimate() {
        return new CostEstimateResponse(
                0,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                List.of()
        );
    }

    @Test
    void savesReportWithUnpredictablePublicIdAndDoesNotClaimEmailWasSent() {
        when(reports.save(any())).thenAnswer(i -> i.getArgument(0));

        var result = controller.save(
                new ReportController.SaveRequest(
                        estimate(),
                        null,
                        null,
                        null,
                        null,
                        false
                )
        );

        assertEquals(32, result.publicId().length());
        assertEquals("NOT_REQUESTED", result.emailStatus());

        verify(leads, never()).save(any());
        verify(emailService, never()).sendSavedReport(any(), any(), any());
    }

    @Test
    void publicLookupReturnsEstimateWithoutLeadFields() {
        var report = new SavedReport(
                "abcdefghijklmnopqrstuvwxyz123456",
                "{\"workloadCount\":0,\"totalCurrentMonthlyCost\":0,\"totalOptimizedMonthlyCost\":0,\"totalMonthlySavings\":0,\"totalSavingsPercentage\":0,\"totalAnnualCost\":0,\"totalAnnualSavings\":0,\"workloads\":[]}"
        );

        when(reports.findByPublicId(report.getPublicId()))
                .thenReturn(Optional.of(report));

        var result = controller.get(report.getPublicId());

        assertEquals(report.getPublicId(), result.publicId());
        assertEquals(BigDecimal.ZERO, result.report().totalCurrentMonthlyCost());
        assertFalse(result.toString().contains("email"));
    }
}