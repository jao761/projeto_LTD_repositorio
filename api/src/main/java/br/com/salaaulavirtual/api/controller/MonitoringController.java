package br.com.salaaulavirtual.api.controller;

import br.com.salaaulavirtual.api.dto.AnomalyProcessingRequest;
import br.com.salaaulavirtual.api.dto.AnomalyProcessingResponse;
import br.com.salaaulavirtual.api.dto.MonitoringBatchResponse;
import br.com.salaaulavirtual.api.dto.MonitoringPayloadRequest;
import br.com.salaaulavirtual.api.service.AnomalyDetectorService;
import br.com.salaaulavirtual.api.service.MonitoringIngestionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/monitoring")
public class MonitoringController {

    private final MonitoringIngestionService monitoringIngestionService;
    private final AnomalyDetectorService anomalyDetectorService;

    public MonitoringController(MonitoringIngestionService monitoringIngestionService,
                                AnomalyDetectorService anomalyDetectorService) {
        this.monitoringIngestionService = monitoringIngestionService;
        this.anomalyDetectorService = anomalyDetectorService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createSingle(@Valid @RequestBody MonitoringPayloadRequest payload) {
        var storedRecord = monitoringIngestionService.ingestSingle(payload);
        AnomalyProcessingResponse anomalyProcessing = anomalyDetectorService.processStoredRecords(List.of(storedRecord));
        return Map.of(
                "mensagem", "Registro recebido com sucesso",
                "deviceId", storedRecord.device().getId(),
                "processamentoAnomalias", anomalyProcessing
        );
    }

    @PostMapping("/batch")
    @ResponseStatus(HttpStatus.CREATED)
    public MonitoringBatchResponse createBatch(@RequestBody @NotEmpty List<@Valid MonitoringPayloadRequest> payloads) {
        return monitoringIngestionService.ingestBatch(payloads);
    }

    @PostMapping("/anomalies/process")
    public AnomalyProcessingResponse processStoredMetrics(@Valid @RequestBody AnomalyProcessingRequest request) {
        return anomalyDetectorService.processByMetricIds(request.metricIds());
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}
