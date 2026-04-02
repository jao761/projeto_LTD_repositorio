package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.dto.DeviceMetricsViewResponse;
import br.com.salaaulavirtual.api.model.Device;
import br.com.salaaulavirtual.api.model.DeviceMetrics;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class DeviceMetricsService {

    private final AtomicLong sequence = new AtomicLong(1);
    private final List<DeviceMetrics> metrics = new CopyOnWriteArrayList<>();

    public DeviceMetrics save(Device device, LocalDateTime timestamp, Double latencyMs, Double jitterMs, Double packetLoss, String status) {
        DeviceMetrics metric = new DeviceMetrics(
                sequence.getAndIncrement(),
                device,
                timestamp,
                latencyMs,
                jitterMs,
                packetLoss,
                status
        );
        metrics.add(metric);
        return metric;
    }

    public List<DeviceMetrics> findAll() {
        return new ArrayList<>(metrics);
    }

    public List<DeviceMetricsViewResponse> findAllForView() {
        return metrics.stream()
                .sorted(Comparator.comparing(DeviceMetrics::getTimestamp).reversed())
                .map(this::toViewResponse)
                .toList();
    }

    public List<DeviceMetricsViewResponse> findByDeviceIdForView(UUID deviceId) {
        return metrics.stream()
                .filter(item -> item.getDevice().getId().equals(deviceId))
                .sorted(Comparator.comparing(DeviceMetrics::getTimestamp).reversed())
                .map(this::toViewResponse)
                .toList();
    }

    public DeviceMetrics findLatestByDeviceId(UUID deviceId) {
        return metrics.stream()
                .filter(item -> item.getDevice().getId().equals(deviceId))
                .max(Comparator.comparing(DeviceMetrics::getTimestamp))
                .orElse(null);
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
}
