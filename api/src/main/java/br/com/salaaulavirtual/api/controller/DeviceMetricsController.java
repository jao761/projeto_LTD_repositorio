package br.com.salaaulavirtual.api.controller;

import br.com.salaaulavirtual.api.dto.DeviceMetricsViewResponse;
import br.com.salaaulavirtual.api.service.DeviceMetricsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/metrics")
public class DeviceMetricsController {

    private final DeviceMetricsService deviceMetricsService;

    public DeviceMetricsController(DeviceMetricsService deviceMetricsService) {
        this.deviceMetricsService = deviceMetricsService;
    }

    @GetMapping
    public List<DeviceMetricsViewResponse> listMetrics() {
        return deviceMetricsService.findAllForView();
    }

    @GetMapping("/devices/{deviceId}")
    public List<DeviceMetricsViewResponse> listMetricsByDevice(@PathVariable UUID deviceId) {
        return deviceMetricsService.findByDeviceIdForView(deviceId);
    }
}
