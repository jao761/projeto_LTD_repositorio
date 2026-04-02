package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.dto.DeviceSnapshotResponse;
import br.com.salaaulavirtual.api.dto.MonitoringBatchResponse;
import br.com.salaaulavirtual.api.dto.MonitoringPayloadRequest;
import br.com.salaaulavirtual.api.model.Device;
import br.com.salaaulavirtual.api.model.DeviceIdentity;
import br.com.salaaulavirtual.api.model.DeviceMetrics;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class MonitoringIngestionService {

    private final DeviceService deviceService;
    private final DeviceIdentityService deviceIdentityService;
    private final DeviceMetricsService deviceMetricsService;

    public MonitoringIngestionService(
            DeviceService deviceService,
            DeviceIdentityService deviceIdentityService,
            DeviceMetricsService deviceMetricsService
    ) {
        this.deviceService = deviceService;
        this.deviceIdentityService = deviceIdentityService;
        this.deviceMetricsService = deviceMetricsService;
    }

    public MonitoringBatchResponse ingestBatch(List<MonitoringPayloadRequest> payloads) {
        List<UUID> deviceIds = payloads.stream()
                .map(this::ingestSingle)
                .map(Device::getId)
                .distinct()
                .toList();

        return new MonitoringBatchResponse(payloads.size(), deviceIds);
    }

    public Device ingestSingle(MonitoringPayloadRequest payload) {
        Device device = deviceService.createOrUpdate(payload.mac(), payload.ip(), payload.timestamp());
        deviceIdentityService.registerIdentity(device, payload.mac(), payload.ip(), payload.timestamp());
        deviceMetricsService.save(
                device,
                payload.timestamp(),
                payload.latencyMs(),
                payload.jitterMs(),
                payload.packetLoss(),
                payload.status()
        );
        return device;
    }

    public List<DeviceSnapshotResponse> getDeviceSnapshots() {
        return deviceService.findAll().stream()
                .map(device -> {
                    DeviceIdentity identity = deviceIdentityService.findLatestByDevice(device.getId());
                    DeviceMetrics metrics = deviceMetricsService.findLatestByDeviceId(device.getId());

                    return new DeviceSnapshotResponse(
                            device.getId(),
                            device.getName(),
                            device.getSector(),
                            device.getFirstSeen(),
                            device.getLastSeen(),
                            identity != null ? identity.getIpAddress() : null,
                            identity != null ? identity.getMacAddress() : null,
                            metrics != null ? metrics.getStatus() : null,
                            metrics != null ? metrics.getLatencyMs() : null,
                            metrics != null ? metrics.getJitterMs() : null,
                            metrics != null ? metrics.getPacketLoss() : null
                    );
                })
                .toList();
    }
}
