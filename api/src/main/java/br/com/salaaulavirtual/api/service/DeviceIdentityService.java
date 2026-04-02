package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.model.Device;
import br.com.salaaulavirtual.api.model.DeviceIdentity;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class DeviceIdentityService {

    private final AtomicLong sequence = new AtomicLong(1);
    private final List<DeviceIdentity> identities = new CopyOnWriteArrayList<>();

    public DeviceIdentity registerIdentity(Device device, String macAddress, String ipAddress, LocalDateTime timestamp) {
        DeviceIdentity latest = findLatestByDevice(device.getId());
        if (latest != null
                && latest.getMacAddress().equalsIgnoreCase(macAddress)
                && safeEquals(latest.getIpAddress(), ipAddress)) {
            latest.setTimestamp(timestamp);
            return latest;
        }

        DeviceIdentity identity = new DeviceIdentity(
                sequence.getAndIncrement(),
                device,
                macAddress,
                ipAddress,
                timestamp
        );
        identities.add(identity);
        return identity;
    }

    public List<DeviceIdentity> findAll() {
        return new ArrayList<>(identities);
    }

    public DeviceIdentity findLatestByDevice(UUID deviceId) {
        return identities.stream()
                .filter(identity -> identity.getDevice().getId().equals(deviceId))
                .max(Comparator.comparing(DeviceIdentity::getTimestamp))
                .orElse(null);
    }

    private boolean safeEquals(String value1, String value2) {
        if (value1 == null) {
            return value2 == null;
        }
        return value1.equals(value2);
    }
}
