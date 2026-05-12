package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.domain.model.Device;
import br.com.salaaulavirtual.api.domain.model.DeviceIdentity;
import br.com.salaaulavirtual.api.domain.model.DeviceMetrics;
import br.com.salaaulavirtual.api.dto.DeviceMetricsViewResponse;
import br.com.salaaulavirtual.api.repository.DeviceMetricsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DeviceMetricsService {

    private final DeviceMetricsRepository deviceMetricsRepository;
    private final DeviceIdentityService deviceIdentityService;

    public DeviceMetricsService(DeviceMetricsRepository deviceMetricsRepository,
                                DeviceIdentityService deviceIdentityService) {
        this.deviceMetricsRepository = deviceMetricsRepository;
        this.deviceIdentityService = deviceIdentityService;
    }

    @Transactional
    public DeviceMetrics save(Device device, LocalDateTime timestamp, Double latencyMs, Double jitterMs,
                              Double packetLoss, Integer sentPackets, Integer receivedPackets, String status) {
        DeviceMetrics deviceMetrics = new DeviceMetrics();
        deviceMetrics.setDevice(device);
        deviceMetrics.setTimestamp(timestamp);
        deviceMetrics.setLatencyMs(latencyMs);
        deviceMetrics.setJitterMs(jitterMs);
        deviceMetrics.setPacketLoss(packetLoss);
        deviceMetrics.setSentPackets(sentPackets);
        deviceMetrics.setReceivedPackets(receivedPackets);
        deviceMetrics.setStatus(status);
        return deviceMetricsRepository.save(deviceMetrics);
    }

    @Transactional(readOnly = true)
    public List<DeviceMetrics> findAll() {
        return deviceMetricsRepository.findAllByOrderByTimestampDesc();
    }

    @Transactional(readOnly = true)
    public List<DeviceMetricsViewResponse> findAllForView() {
        return deviceMetricsRepository.findAllByOrderByTimestampDesc().stream()
                .map(this::toViewResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DeviceMetricsViewResponse> findByDeviceIdForView(UUID deviceId) {
        return deviceMetricsRepository.findByDeviceIdOrderByTimestampDesc(deviceId).stream()
                .map(this::toViewResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DeviceMetrics findLatestByDeviceId(UUID deviceId) {
        return deviceMetricsRepository.findFirstByDeviceIdOrderByTimestampDesc(deviceId).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<MonitoringStoredRecord> findStoredRecordsByMetricIds(Collection<Long> metricIds) {
        return deviceMetricsRepository.findAllById(metricIds).stream()
                .map(this::toStoredRecord)
                .sorted((left, right) -> left.timestamp().compareTo(right.timestamp()))
                .toList();
    }

    private DeviceMetricsViewResponse toViewResponse(DeviceMetrics metric) {
        return new DeviceMetricsViewResponse(
                metric.getId(),
                metric.getDevice().getId(),
                metric.getDevice().getName(),
                metric.getTimestamp(),
                metric.getLatencyMs(),
                metric.getJitterMs(),
                metric.getPacketLoss(),
                metric.getStatus()
        );
    }

    private MonitoringStoredRecord toStoredRecord(DeviceMetrics metric) {
        DeviceIdentity identity = deviceIdentityService.findLatestByDeviceUntil(
                metric.getDevice().getId(),
                metric.getTimestamp()
        );
        return new MonitoringStoredRecord(
                metric.getDevice(),
                metric,
                identity != null ? identity.getIpAddress() : null,
                identity != null ? identity.getMacAddress() : null,
                metric.getTimestamp()
        );
    }
}
