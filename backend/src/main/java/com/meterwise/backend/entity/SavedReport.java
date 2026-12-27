package com.meterwise.backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "saved_reports", indexes = @Index(name = "ix_report_public_id", columnList = "public_id", unique = true))
public class SavedReport {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "public_id", nullable = false, length = 64, unique = true) private String publicId;
    @Lob @Column(name = "report_json", nullable = false, columnDefinition = "LONGTEXT") private String reportJson;
    @Column(nullable = false) private Instant createdAt;

    protected SavedReport() {}
    public SavedReport(String publicId, String reportJson) { this.publicId = publicId; this.reportJson = reportJson; this.createdAt = Instant.now(); }
    public String getPublicId() { return publicId; }
    public String getReportJson() { return reportJson; }
    public Instant getCreatedAt() { return createdAt; }
}
