CREATE TABLE IF NOT EXISTS device (
    id UUID PRIMARY KEY,
    name VARCHAR(100),
    sector VARCHAR(100),
    first_seen TIMESTAMP NOT NULL,
    last_seen TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS "switch" (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    location VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS switch_port (
    id BIGSERIAL PRIMARY KEY,
    switch_id BIGINT NOT NULL,
    port_number INTEGER NOT NULL,
    CONSTRAINT fk_switch_port_switch
        FOREIGN KEY (switch_id)
        REFERENCES "switch" (id),
    CONSTRAINT uq_switch_port_switch_port
        UNIQUE (switch_id, port_number)
);

CREATE TABLE IF NOT EXISTS device_identity (
    id BIGSERIAL PRIMARY KEY,
    device_id UUID NOT NULL,    
    mac_address VARCHAR(17) NOT NULL,
    ip_address VARCHAR(45),
    "timestamp" TIMESTAMP NOT NULL,
    CONSTRAINT fk_device_identity_device
        FOREIGN KEY (device_id)
        REFERENCES device (id)
);

CREATE TABLE IF NOT EXISTS device_metrics (
    id BIGSERIAL PRIMARY KEY,
    device_id UUID NOT NULL,
    "timestamp" TIMESTAMP NOT NULL,
    latency_ms DOUBLE PRECISION,
    jitter_ms DOUBLE PRECISION,
    packet_loss DOUBLE PRECISION,
    sent_packets INTEGER,
    received_packets INTEGER,
    status VARCHAR(20),
    CONSTRAINT fk_device_metrics_device
        FOREIGN KEY (device_id)
        REFERENCES device (id)
);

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

CREATE TABLE IF NOT EXISTS connection (
    id BIGSERIAL PRIMARY KEY,
    device_id UUID NOT NULL,
    switch_port_id BIGINT NOT NULL,
    connected_at TIMESTAMP NOT NULL,
    disconnected_at TIMESTAMP,
    CONSTRAINT fk_connection_device
        FOREIGN KEY (device_id)
        REFERENCES device (id),
    CONSTRAINT fk_connection_switch_port
        FOREIGN KEY (switch_port_id)
        REFERENCES switch_port (id)
);

CREATE INDEX IF NOT EXISTS idx_device_last_seen
    ON device (last_seen);

CREATE INDEX IF NOT EXISTS idx_device_identity_device_timestamp
    ON device_identity (device_id, "timestamp" DESC);

CREATE INDEX IF NOT EXISTS idx_device_identity_mac_address
    ON device_identity (mac_address);

CREATE INDEX IF NOT EXISTS idx_device_metrics_device_timestamp
    ON device_metrics (device_id, "timestamp" DESC);

CREATE INDEX IF NOT EXISTS idx_device_metrics_status
    ON device_metrics (status);

CREATE INDEX IF NOT EXISTS idx_anomaly_history_device_timestamp
    ON anomaly_analysis_history (device_id, "timestamp" DESC);

CREATE INDEX IF NOT EXISTS idx_anomaly_history_alert_final
    ON anomaly_analysis_history (alert_final);

CREATE INDEX IF NOT EXISTS idx_connection_device
    ON connection (device_id);

CREATE INDEX IF NOT EXISTS idx_connection_switch_port
    ON connection (switch_port_id);
