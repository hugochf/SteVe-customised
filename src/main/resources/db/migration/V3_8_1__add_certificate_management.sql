-- Add certificate management tables for OCPP 1.6 Security Whitepaper support
-- Based on OCPP 1.6 Security Whitepaper Edition 3, Section 5.11-5.12

CREATE TABLE IF NOT EXISTS installed_certificate (
    certificate_id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    charge_box_id VARCHAR(255) NOT NULL COLLATE utf8mb3_unicode_ci,
    certificate_type VARCHAR(50) NOT NULL,
    certificate_data TEXT NOT NULL,
    installed_timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    installation_status VARCHAR(20) NOT NULL,
    ocpp_task_id INT,
    notes TEXT,
    PRIMARY KEY (certificate_id),
    INDEX idx_charge_box_id (charge_box_id),
    INDEX idx_certificate_type (certificate_type),
    INDEX idx_installed_timestamp (installed_timestamp),
    INDEX idx_installation_status (installation_status),
    CONSTRAINT FK_certificate_charge_box_id FOREIGN KEY (charge_box_id) 
        REFERENCES charge_box (charge_box_id) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci;

-- Create view for easy certificate history querying
CREATE OR REPLACE VIEW v_certificate_history AS
SELECT 
    ic.certificate_id,
    ic.charge_box_id,
    cb.description AS charge_box_description,
    ic.certificate_type,
    ic.installed_timestamp,
    ic.installation_status,
    ic.ocpp_task_id,
    ic.notes,
    SUBSTRING(ic.certificate_data, 1, 100) AS certificate_preview
FROM installed_certificate ic
JOIN charge_box cb ON ic.charge_box_id = cb.charge_box_id
ORDER BY ic.installed_timestamp DESC;

