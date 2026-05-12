package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.domain.model.Device;
import br.com.salaaulavirtual.api.domain.model.DeviceIdentity;
import br.com.salaaulavirtual.api.repository.DeviceIdentityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DeviceIdentityService {

    private final DeviceIdentityRepository deviceIdentityRepository;

    public DeviceIdentityService(DeviceIdentityRepository deviceIdentityRepository) {
        this.deviceIdentityRepository = deviceIdentityRepository;
    }

    @Transactional
    public DeviceIdentity registerIdentity(Device device, String macAddress, String ipAddress, LocalDateTime timestamp) {
        DeviceIdentity latestIdentity = findLatestByDevice(device.getId());

        if (latestIdentity != null
                && latestIdentity.getMacAddress().equalsIgnoreCase(macAddress)
                && safeEquals(latestIdentity.getIpAddress(), ipAddress)) {
            latestIdentity.setTimestamp(timestamp);
            return deviceIdentityRepository.save(latestIdentity);
        }

        DeviceIdentity identity = new DeviceIdentity();
        identity.setDevice(device);
        identity.setMacAddress(macAddress.trim().toUpperCase());
        identity.setIpAddress(ipAddress);
        identity.setTimestamp(timestamp);
        return deviceIdentityRepository.save(identity);
    }

    @Transactional(readOnly = true)
    public List<DeviceIdentity> findAll() {
        return deviceIdentityRepository.findAll();
    }

    @Transactional(readOnly = true)
    public DeviceIdentity findLatestByDevice(UUID deviceId) {
        return deviceIdentityRepository.findFirstByDeviceIdOrderByTimestampDesc(deviceId).orElse(null);
    }

    @Transactional(readOnly = true)
    public DeviceIdentity findLatestByDeviceUntil(UUID deviceId, LocalDateTime timestamp) {
        return deviceIdentityRepository.findFirstByDeviceIdAndTimestampLessThanEqualOrderByTimestampDesc(deviceId, timestamp)
                .orElse(null);
    }

    private boolean safeEquals(String left, String right) {
        if (left == null) {
            return right == null;
        }
        return left.equals(right);
    }
}
