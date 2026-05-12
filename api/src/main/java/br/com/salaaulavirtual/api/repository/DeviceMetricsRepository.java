package br.com.salaaulavirtual.api.repository;

import br.com.salaaulavirtual.api.domain.model.DeviceMetrics;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeviceMetricsRepository extends JpaRepository<DeviceMetrics, Long> {

    List<DeviceMetrics> findAllByOrderByTimestampDesc();

    List<DeviceMetrics> findByDeviceIdOrderByTimestampDesc(UUID deviceId);

    Optional<DeviceMetrics> findFirstByDeviceIdOrderByTimestampDesc(UUID deviceId);
}
