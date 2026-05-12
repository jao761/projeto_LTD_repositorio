package br.com.salaaulavirtual.api.repository;

import br.com.salaaulavirtual.api.domain.model.DeviceIdentity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DeviceIdentityRepository extends JpaRepository<DeviceIdentity, Long> {

    Optional<DeviceIdentity> findFirstByDeviceIdOrderByTimestampDesc(UUID deviceId);

    Optional<DeviceIdentity> findFirstByDeviceIdAndTimestampLessThanEqualOrderByTimestampDesc(UUID deviceId,
                                                                                               java.time.LocalDateTime timestamp);

    Optional<DeviceIdentity> findFirstByMacAddressIgnoreCaseOrderByTimestampDesc(String macAddress);
}
