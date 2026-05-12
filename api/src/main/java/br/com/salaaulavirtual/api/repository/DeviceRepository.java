package br.com.salaaulavirtual.api.repository;

import br.com.salaaulavirtual.api.domain.model.Device;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DeviceRepository extends JpaRepository<Device, UUID> {

    List<Device> findAllByOrderByLastSeenDesc();
}
