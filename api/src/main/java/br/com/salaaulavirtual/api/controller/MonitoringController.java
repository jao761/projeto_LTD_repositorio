package br.com.salaaulavirtual.api.controller;

import br.com.salaaulavirtual.api.dto.MonitoringBatchResponse;
import br.com.salaaulavirtual.api.dto.MonitoringPayloadRequest;
import br.com.salaaulavirtual.api.model.Device;
import jakarta.validation.constraints.NotEmpty;
import br.com.salaaulavirtual.api.service.MonitoringIngestionService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/monitoring")
public class MonitoringController {

    private final MonitoringIngestionService monitoringIngestionService;

    public MonitoringController(MonitoringIngestionService monitoringIngestionService) {
        this.monitoringIngestionService = monitoringIngestionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createSingle(@Valid @RequestBody MonitoringPayloadRequest payload) {
        Device device = monitoringIngestionService.ingestSingle(payload);
        return Map.of(
                "mensagem", "Registro recebido com sucesso",
                "deviceId", device.getId()
        );
    }

    @PostMapping("/batch")
    @ResponseStatus(HttpStatus.CREATED)
    public MonitoringBatchResponse createBatch(@RequestBody @NotEmpty List<@Valid MonitoringPayloadRequest> payloads) {
        return monitoringIngestionService.ingestBatch(payloads);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}
