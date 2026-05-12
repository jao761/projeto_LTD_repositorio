package br.com.salaaulavirtual.api.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record AnomalyProcessingRequest(
        @NotEmpty
        List<@NotNull Long> metricIds
) {
}
