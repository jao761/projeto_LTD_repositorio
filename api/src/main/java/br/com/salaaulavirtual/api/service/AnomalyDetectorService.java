package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.domain.model.AnomalyAnalysisHistory;
import br.com.salaaulavirtual.api.dto.AnomalyProcessingResponse;
import br.com.salaaulavirtual.api.repository.AnomalyAnalysisHistoryRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AnomalyDetectorService {

    private final AnomalyAnalysisHistoryRepository anomalyAnalysisHistoryRepository;
    private final DeviceMetricsService deviceMetricsService;
    private final ObjectMapper objectMapper;
    private final String pythonCommand;
    private final Path mlDirectory;
    private final Path inputFile;
    private final Path outputFile;
    private final Path scriptFile;

    public AnomalyDetectorService(
            AnomalyAnalysisHistoryRepository anomalyAnalysisHistoryRepository,
            DeviceMetricsService deviceMetricsService,
            ObjectMapper objectMapper,
            @Value("${monitoring.anomaly-detector.python-command:python}") String pythonCommand,
            @Value("${monitoring.anomaly-detector.directory:../ml/fase-isolation}") String mlDirectory
    ) {
        this.anomalyAnalysisHistoryRepository = anomalyAnalysisHistoryRepository;
        this.deviceMetricsService = deviceMetricsService;
        this.objectMapper = objectMapper;
        this.pythonCommand = pythonCommand;
        this.mlDirectory = Path.of(mlDirectory).toAbsolutePath().normalize();
        this.inputFile = this.mlDirectory.resolve("monitoramento.json");
        this.outputFile = this.mlDirectory.resolve("alertas.json");
        this.scriptFile = this.mlDirectory.resolve("detector-anomalias.py");
    }

    @Transactional
    public AnomalyProcessingResponse processStoredRecords(Collection<MonitoringStoredRecord> storedRecords) {
        if (storedRecords == null || storedRecords.isEmpty()) {
            return new AnomalyProcessingResponse(0, 0, 0, 0, List.of());
        }

        List<MonitoringStoredRecord> records = storedRecords.stream()
                .sorted(Comparator.comparing(MonitoringStoredRecord::timestamp))
                .toList();

        List<MonitoringStoredRecord> onlineRecords = records.stream()
                .filter(this::isOnline)
                .toList();

        int offlineDiscarded = records.size() - onlineRecords.size();
        Map<RecordKey, MlAlertRecord> anomaliesByKey = onlineRecords.isEmpty()
                ? Map.of()
                : runDetector(onlineRecords);

        persistAnalysis(records, anomaliesByKey);

        List<Long> analyzedMetricIds = records.stream()
                .map(record -> record.metric().getId())
                .toList();

        return new AnomalyProcessingResponse(
                records.size(),
                onlineRecords.size(),
                offlineDiscarded,
                anomaliesByKey.size(),
                analyzedMetricIds
        );
    }

    @Transactional
    public AnomalyProcessingResponse processByMetricIds(Collection<Long> metricIds) {
        List<MonitoringStoredRecord> storedRecords = deviceMetricsService.findStoredRecordsByMetricIds(metricIds);
        return processStoredRecords(storedRecords);
    }

    private boolean isOnline(MonitoringStoredRecord record) {
        return record.metric().getStatus() != null
                && !"offline".equalsIgnoreCase(record.metric().getStatus().trim());
    }

    private Map<RecordKey, MlAlertRecord> runDetector(List<MonitoringStoredRecord> onlineRecords) {
        try {
            validateDetectorFiles();
            writeInputFile(onlineRecords);
            executeDetector();
            return loadAnomalies();
        } catch (IOException | InterruptedException exception) {
            throw new IllegalStateException("Falha ao executar o detector de anomalias.", exception);
        }
    }

    private void validateDetectorFiles() throws IOException {
        Files.createDirectories(mlDirectory);
        if (!Files.exists(scriptFile)) {
            throw new IOException("Script do detector nao encontrado em " + scriptFile);
        }
    }

    private void writeInputFile(List<MonitoringStoredRecord> onlineRecords) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(inputFile)) {
            for (MonitoringStoredRecord record : onlineRecords) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("timestamp", record.timestamp().toString());
                row.put("ip", record.ip());
                row.put("mac", record.mac());
                row.put("status", record.metric().getStatus());
                row.put("latencia_ms", record.metric().getLatencyMs());
                row.put("jitter_ms", record.metric().getJitterMs());
                row.put("perda_pacotes_percentual", record.metric().getPacketLoss());
                row.put("pacotes_enviados", record.metric().getSentPackets());
                row.put("pacotes_recebidos", record.metric().getReceivedPackets());
                writer.write(objectMapper.writeValueAsString(row));
                writer.newLine();
            }
        }
    }

    private void executeDetector() throws IOException, InterruptedException {
        Files.deleteIfExists(outputFile);
        ProcessBuilder processBuilder = new ProcessBuilder(pythonCommand, scriptFile.getFileName().toString());
        processBuilder.directory(mlDirectory.toFile());
        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();
        String output;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            output = reader.lines().collect(Collectors.joining(System.lineSeparator()));
        }

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new IOException("Detector retornou codigo " + exitCode + ". Saida: " + output);
        }
    }

    private Map<RecordKey, MlAlertRecord> loadAnomalies() throws IOException {
        if (!Files.exists(outputFile) || Files.size(outputFile) == 0) {
            return Map.of();
        }

        List<MlAlertRecord> alerts = objectMapper.readValue(outputFile.toFile(), new TypeReference<>() {
        });

        return alerts.stream().collect(Collectors.toMap(
                alert -> new RecordKey(alert.timestamp(), alert.ip(), alert.mac()),
                Function.identity(),
                (left, right) -> right,
                HashMap::new
        ));
    }

    private void persistAnalysis(List<MonitoringStoredRecord> records, Map<RecordKey, MlAlertRecord> anomaliesByKey) {
        Map<Long, AnomalyAnalysisHistory> existingByMetricId = anomalyAnalysisHistoryRepository.findByMetricIdIn(
                        records.stream().map(record -> record.metric().getId()).toList()
                ).stream()
                .collect(Collectors.toMap(history -> history.getMetric().getId(), Function.identity()));

        List<AnomalyAnalysisHistory> histories = new ArrayList<>();
        LocalDateTime processedAt = LocalDateTime.now();

        for (MonitoringStoredRecord record : records) {
            AnomalyAnalysisHistory history = existingByMetricId.getOrDefault(
                    record.metric().getId(),
                    new AnomalyAnalysisHistory()
            );

            MlAlertRecord alert = anomaliesByKey.get(new RecordKey(record.timestamp(), record.ip(), record.mac()));
            boolean alertRule = alert != null && "SIM".equalsIgnoreCase(alert.alertaPorRegra());
            boolean alertMl = alert != null && "SIM".equalsIgnoreCase(alert.alertaPorIa());
            boolean alertFinal = alertRule || alertMl;

            history.setDevice(record.device());
            history.setMetric(record.metric());
            history.setTimestamp(record.timestamp());
            history.setIpAddress(record.ip());
            history.setMacAddress(record.mac());
            history.setStatus(record.metric().getStatus());
            history.setLatencyMs(record.metric().getLatencyMs());
            history.setJitterMs(record.metric().getJitterMs());
            history.setPacketLoss(record.metric().getPacketLoss());
            history.setSentPackets(record.metric().getSentPackets());
            history.setReceivedPackets(record.metric().getReceivedPackets());
            history.setAlertRule(alertRule);
            history.setAlertMl(alertMl);
            history.setAlertFinal(alertFinal);
            history.setMlScore(alert != null ? alert.scoreIa() : null);
            history.setSeverity(alert != null ? normalizeSeverity(alert.severidade()) : null);
            history.setProcessedAt(processedAt);
            histories.add(history);
        }

        anomalyAnalysisHistoryRepository.saveAll(histories);
    }

    private String normalizeSeverity(String severity) {
        if (severity == null || severity.isBlank()) {
            return null;
        }
        return severity.trim().toUpperCase(Locale.ROOT);
    }

    private record RecordKey(LocalDateTime timestamp, String ip, String mac) {
    }

    private record MlAlertRecord(
            LocalDateTime timestamp,
            String ip,
            String mac,
            String status,
            Double latencia_ms,
            Double jitter_ms,
            Double perda_pacotes_pct,
            String alerta_por_regra,
            String alerta_por_ia,
            Double score_ia,
            String severidade
    ) {
        String alertaPorRegra() {
            return alerta_por_regra;
        }

        String alertaPorIa() {
            return alerta_por_ia;
        }

        Double scoreIa() {
            return score_ia;
        }
    }
}
