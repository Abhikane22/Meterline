CREATE TABLE models (
    id BIGINT NOT NULL AUTO_INCREMENT,
    provider VARCHAR(30) NOT NULL,
    provider_model_id VARCHAR(150) NOT NULL,
    display_name VARCHAR(150) NOT NULL,
    input_price_per_million DECIMAL(12,6) NOT NULL,
    output_price_per_million DECIMAL(12,6) NOT NULL,
    quality_tier VARCHAR(20) NOT NULL,
    supports_prompt_caching BIT(1) NOT NULL,
    supports_batch BIT(1) NOT NULL,
    active BIT(1) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    cached_input_price_per_million DECIMAL(12,6) NULL,
    batch_input_price_per_million DECIMAL(12,6) NULL,
    batch_output_price_per_million DECIMAL(12,6) NULL,
    pricing_source_url VARCHAR(500) NULL,
    pricing_checked_at DATE NULL,
    cache_write_price_per_million DECIMAL(12,6) NULL,
    pricing_effective_from DATE NULL,
    pricing_effective_to DATE NULL,
    CONSTRAINT pk_models PRIMARY KEY (id),
    CONSTRAINT uk_provider_model UNIQUE (provider, provider_model_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE saved_reports (
    id BIGINT NOT NULL AUTO_INCREMENT,
    public_id VARCHAR(64) NOT NULL,
    report_json LONGTEXT NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT pk_saved_reports PRIMARY KEY (id),
    CONSTRAINT uk_saved_reports_public_id UNIQUE (public_id),
    CONSTRAINT ix_report_public_id UNIQUE (public_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE leads (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(254) NOT NULL,
    company_name VARCHAR(120) NULL,
    role VARCHAR(80) NULL,
    spend_band VARCHAR(40) NULL,
    contact_consent BIT(1) NOT NULL,
    report_public_id VARCHAR(64) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT pk_leads PRIMARY KEY (id),
    INDEX ix_lead_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
