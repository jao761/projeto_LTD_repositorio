package br.com.salaaulavirtual.api.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record DeviceMetricsViewResponse(
        Long id,
        UUID deviceId,
        String deviceName,
        LocalDateTime timestamp,
        Double latencyMs,
        Double jitterMs,
        Double packetLoss,
        String status
) {
}
