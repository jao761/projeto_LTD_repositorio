package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.domain.model.Device;
import br.com.salaaulavirtual.api.domain.model.DeviceMetrics;

import java.time.LocalDateTime;

public record MonitoringStoredRecord(
        Device device,
        DeviceMetrics metric,
        String ip,
        String mac,
        LocalDateTime timestamp
) {
}
