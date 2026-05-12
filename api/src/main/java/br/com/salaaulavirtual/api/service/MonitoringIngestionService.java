package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.domain.model.Device;
import br.com.salaaulavirtual.api.dto.DeviceSnapshotResponse;
import br.com.salaaulavirtual.api.dto.AnomalyProcessingResponse;
import br.com.salaaulavirtual.api.dto.MonitoringBatchResponse;
import br.com.salaaulavirtual.api.dto.MonitoringPayloadRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class MonitoringIngestionService {

    private final DeviceService deviceService;
    private final DeviceIdentityService deviceIdentityService;
    private final DeviceMetricsService deviceMetricsService;
    private final AnomalyDetectorService anomalyDetectorService;

    public MonitoringIngestionService(DeviceService deviceService, DeviceIdentityService deviceIdentityService,
                                      DeviceMetricsService deviceMetricsService,
                                      AnomalyDetectorService anomalyDetectorService) {
        this.deviceService = deviceService;
        this.deviceIdentityService = deviceIdentityService;
        this.deviceMetricsService = deviceMetricsService;
        this.anomalyDetectorService = anomalyDetectorService;
    }

    public MonitoringBatchResponse ingestBatch(List<MonitoringPayloadRequest> payloads) {
        List<MonitoringStoredRecord> storedRecords = payloads.stream()
                .map(this::ingestSingle)
                .toList();

        List<UUID> deviceIds = storedRecords.stream()
                .map(record -> record.device().getId())
                .distinct()
                .toList();

        AnomalyProcessingResponse anomalyProcessing = anomalyDetectorService.processStoredRecords(storedRecords);

        return new MonitoringBatchResponse(payloads.size(), deviceIds, anomalyProcessing);
    }

    public MonitoringStoredRecord ingestSingle(MonitoringPayloadRequest payload) {
        Device device = deviceService.createOrUpdate(
                payload.mac(),
                payload.ip(),
                payload.timestamp()
        );

        deviceIdentityService.registerIdentity(
                device,
                payload.mac(),
                payload.ip(),
                payload.timestamp()
        );

        var metrics = deviceMetricsService.save(
                device,
                payload.timestamp(),
                payload.latencyMs(),
                payload.jitterMs(),
                payload.packetLoss(),
                payload.sentPackets(),
                payload.receivedPackets(),
                payload.status()
        );

        return new MonitoringStoredRecord(
                device,
                metrics,
                payload.ip(),
                payload.mac().trim().toUpperCase(),
                payload.timestamp()
        );
    }

    public List<DeviceSnapshotResponse> getDeviceSnapshots() {
        return deviceService.findAll().stream()
                .map(this::toSnapshotResponse)
                .toList();
    }

    private DeviceSnapshotResponse toSnapshotResponse(Device device) {
        var latestIdentity = deviceIdentityService.findLatestByDevice(device.getId());
        var latestMetrics = deviceMetricsService.findLatestByDeviceId(device.getId());

        return new DeviceSnapshotResponse(
                device.getId(),
                device.getName(),
                device.getSector(),
                device.getFirstSeen(),
                device.getLastSeen(),
                latestIdentity != null ? latestIdentity.getIpAddress() : null,
                latestIdentity != null ? latestIdentity.getMacAddress() : null,
                latestMetrics != null ? latestMetrics.getStatus() : null,
                latestMetrics != null ? latestMetrics.getLatencyMs() : null,
                latestMetrics != null ? latestMetrics.getJitterMs() : null,
                latestMetrics != null ? latestMetrics.getPacketLoss() : null
        );
    }
}
