ALTER TABLE device_metrics
    ADD COLUMN IF NOT EXISTS sent_packets INTEGER,
    ADD COLUMN IF NOT EXISTS received_packets INTEGER;

CREATE TABLE IF NOT EXISTS anomaly_analysis_history (
    id BIGSERIAL PRIMARY KEY,
    device_id UUID NOT NULL,
    metric_id BIGINT NOT NULL,
    "timestamp" TIMESTAMP NOT NULL,
    ip_address VARCHAR(45),
    mac_address VARCHAR(17),
    status VARCHAR(30),
    latency_ms DOUBLE PRECISION,
    jitter_ms DOUBLE PRECISION,
    packet_loss DOUBLE PRECISION,
    sent_packets INTEGER,
    received_packets INTEGER,
    alert_rule BOOLEAN NOT NULL DEFAULT FALSE,
    alert_ml BOOLEAN NOT NULL DEFAULT FALSE,
    alert_final BOOLEAN NOT NULL DEFAULT FALSE,
    ml_score DOUBLE PRECISION,
    severity VARCHAR(20),
    processed_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_anomaly_history_device
        FOREIGN KEY (device_id)
        REFERENCES device (id),
    CONSTRAINT fk_anomaly_history_metric
        FOREIGN KEY (metric_id)
        REFERENCES device_metrics (id),
    CONSTRAINT uq_anomaly_history_metric
        UNIQUE (metric_id)
);

CREATE INDEX IF NOT EXISTS idx_anomaly_history_device_timestamp
    ON anomaly_analysis_history (device_id, "timestamp" DESC);

CREATE INDEX IF NOT EXISTS idx_anomaly_history_alert_final
    ON anomaly_analysis_history (alert_final);
