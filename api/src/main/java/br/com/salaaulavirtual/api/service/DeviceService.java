package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.domain.model.Device;
import br.com.salaaulavirtual.api.domain.model.DeviceIdentity;
import br.com.salaaulavirtual.api.repository.DeviceIdentityRepository;
import br.com.salaaulavirtual.api.repository.DeviceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceIdentityRepository deviceIdentityRepository;

    public DeviceService(DeviceRepository deviceRepository, DeviceIdentityRepository deviceIdentityRepository) {
        this.deviceRepository = deviceRepository;
        this.deviceIdentityRepository = deviceIdentityRepository;
    }

    @Transactional
    public Device createOrUpdate(String macAddress, String ipAddress, LocalDateTime timestamp) {
        String normalizedMacAddress = normalizeMac(macAddress);

        Device device = deviceIdentityRepository.findFirstByMacAddressIgnoreCaseOrderByTimestampDesc(normalizedMacAddress)
                .map(DeviceIdentity::getDevice)
                .orElseGet(() -> new Device(
                        UUID.randomUUID(),
                        "Dispositivo " + ipAddress,
                        "Nao definido",
                        timestamp,
                        timestamp
                ));

        if (device.getFirstSeen() == null) {
            device.setFirstSeen(timestamp);
        }
        if (device.getName() == null || device.getName().isBlank()) {
            device.setName("Dispositivo " + ipAddress);
        }
        if (device.getSector() == null || device.getSector().isBlank()) {
            device.setSector("Nao definido");
        }

        device.setLastSeen(timestamp);
        return deviceRepository.save(device);
    }

    @Transactional(readOnly = true)
    public List<Device> findAll() {
        return deviceRepository.findAllByOrderByLastSeenDesc();
    }

    @Transactional(readOnly = true)
    public Device findById(UUID id) {
        return deviceRepository.findById(id).orElse(null);
    }

    private String normalizeMac(String macAddress) {
        return macAddress.trim().toUpperCase();
    }
}
