package br.com.salaaulavirtual.api.controller;

import br.com.salaaulavirtual.api.dto.DeviceSnapshotResponse;
import br.com.salaaulavirtual.api.service.MonitoringIngestionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final MonitoringIngestionService monitoringIngestionService;

    public DeviceController(MonitoringIngestionService monitoringIngestionService) {
        this.monitoringIngestionService = monitoringIngestionService;
    }

    @GetMapping
    public List<DeviceSnapshotResponse> listDevices() {
        return monitoringIngestionService.getDeviceSnapshots();
    }
}
