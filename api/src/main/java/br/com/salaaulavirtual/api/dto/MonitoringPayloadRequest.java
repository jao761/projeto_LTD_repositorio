package br.com.salaaulavirtual.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record MonitoringPayloadRequest(
        @NotNull
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime timestamp,

        @NotBlank
        String ip,

        @NotBlank
        String mac,

        @NotBlank
        String status,

        @JsonProperty("latencia_ms")
        Double latencyMs,

        @JsonProperty("jitter_ms")
        Double jitterMs,

        @JsonProperty("perda_pacotes_percentual")
        Double packetLoss,

        @JsonProperty("pacotes_enviados")
        Integer sentPackets,

        @JsonProperty("pacotes_recebidos")
        Integer receivedPackets
) {
}
