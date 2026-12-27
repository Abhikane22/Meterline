package com.meterwise.backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "leads", indexes = @Index(name = "ix_lead_email", columnList = "email"))
public class Lead {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 254) private String email;
    @Column(length = 120) private String companyName;
    @Column(length = 80) private String role;
    @Column(name = "spend_band", length = 40) private String spendBand;
    @Column(nullable = false) private boolean contactConsent;
    @Column(nullable = false, length = 64) private String reportPublicId;
    @Column(nullable = false) private Instant createdAt;
    protected Lead() {}
    public Lead(String email, String companyName, String role, String spendBand, boolean contactConsent, String reportPublicId) {
        this.email=email; this.companyName=companyName; this.role=role; this.spendBand=spendBand; this.contactConsent=contactConsent; this.reportPublicId=reportPublicId; this.createdAt=Instant.now();
    }
    public String getEmail() { return email; }
    public String getReportPublicId() { return reportPublicId; }
}
