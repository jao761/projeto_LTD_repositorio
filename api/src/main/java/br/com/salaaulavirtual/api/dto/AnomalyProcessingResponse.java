package br.com.salaaulavirtual.api.dto;

import java.util.List;

public record AnomalyProcessingResponse(
        Integer totalRecebidos,
        Integer enviadosParaModelo,
        Integer offlineDescartados,
        Integer anomaliasDetectadas,
        List<Long> metricIdsAnalisados
) {
}
