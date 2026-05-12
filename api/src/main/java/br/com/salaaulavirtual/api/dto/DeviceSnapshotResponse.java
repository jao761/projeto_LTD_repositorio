package br.com.salaaulavirtual.api.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record DeviceSnapshotResponse(
        UUID id,
        String name,
        String sector,
        LocalDateTime firstSeen,
        LocalDateTime lastSeen,
        String ip,
        String mac,
        String status,
        Double latencyMs,
        Double jitterMs,
        Double packetLoss
) {
}
