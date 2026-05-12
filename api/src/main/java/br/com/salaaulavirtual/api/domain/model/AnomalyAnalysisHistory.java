package br.com.salaaulavirtual.api.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(name = "anomaly_analysis_history", uniqueConstraints = {
        @UniqueConstraint(name = "uq_anomaly_analysis_history_metric", columnNames = "metric_id")
})
public class AnomalyAnalysisHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @ManyToOne(optional = false)
    @JoinColumn(name = "metric_id", nullable = false)
    private DeviceMetrics metric;

    @Column(name = "\"timestamp\"", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "mac_address", length = 17)
    private String macAddress;

    @Column(name = "status", length = 30)
    private String status;

    @Column(name = "latency_ms")
    private Double latencyMs;

    @Column(name = "jitter_ms")
    private Double jitterMs;

    @Column(name = "packet_loss")
    private Double packetLoss;

    @Column(name = "sent_packets")
    private Integer sentPackets;

    @Column(name = "received_packets")
    private Integer receivedPackets;

    @Column(name = "alert_rule", nullable = false)
    private Boolean alertRule;

    @Column(name = "alert_ml", nullable = false)
    private Boolean alertMl;

    @Column(name = "alert_final", nullable = false)
    private Boolean alertFinal;

    @Column(name = "ml_score")
    private Double mlScore;

    @Column(name = "severity", length = 20)
    private String severity;

    @Column(name = "processed_at", nullable = false)
    private LocalDateTime processedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Device getDevice() {
        return device;
    }

    public void setDevice(Device device) {
        this.device = device;
    }

    public DeviceMetrics getMetric() {
        return metric;
    }

    public void setMetric(DeviceMetrics metric) {
        this.metric = metric;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getLatencyMs() {
        return latencyMs;
    }

    public void setLatencyMs(Double latencyMs) {
        this.latencyMs = latencyMs;
    }

    public Double getJitterMs() {
        return jitterMs;
    }

    public void setJitterMs(Double jitterMs) {
        this.jitterMs = jitterMs;
    }

    public Double getPacketLoss() {
        return packetLoss;
    }

    public void setPacketLoss(Double packetLoss) {
        this.packetLoss = packetLoss;
    }

    public Integer getSentPackets() {
        return sentPackets;
    }

    public void setSentPackets(Integer sentPackets) {
        this.sentPackets = sentPackets;
    }

    public Integer getReceivedPackets() {
        return receivedPackets;
    }

    public void setReceivedPackets(Integer receivedPackets) {
        this.receivedPackets = receivedPackets;
    }

    public Boolean getAlertRule() {
        return alertRule;
    }

    public void setAlertRule(Boolean alertRule) {
        this.alertRule = alertRule;
    }

    public Boolean getAlertMl() {
        return alertMl;
    }

    public void setAlertMl(Boolean alertMl) {
        this.alertMl = alertMl;
    }

    public Boolean getAlertFinal() {
        return alertFinal;
    }

    public void setAlertFinal(Boolean alertFinal) {
        this.alertFinal = alertFinal;
    }

    public Double getMlScore() {
        return mlScore;
    }

    public void setMlScore(Double mlScore) {
        this.mlScore = mlScore;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }
}
