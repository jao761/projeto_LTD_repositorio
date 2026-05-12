package br.com.salaaulavirtual.api.dto;

import java.util.List;
import java.util.UUID;

public record MonitoringBatchResponse(
        Integer quantidade,
        List<UUID> deviceIds,
        AnomalyProcessingResponse processamentoAnomalias
) {
}
