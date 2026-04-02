package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.model.Device;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class DeviceService {

    private final Map<UUID, Device> devices = new ConcurrentHashMap<>();
    private final Map<String, UUID> deviceByMac = new ConcurrentHashMap<>();

    public Device createOrUpdate(String mac, String ip, LocalDateTime timestamp) {
        UUID deviceId = deviceByMac.computeIfAbsent(normalizeMac(mac), key -> UUID.randomUUID());
        Device device = devices.get(deviceId);

        if (device == null) {
            device = new Device(
                    deviceId,
                    "Dispositivo " + ip,
                    "Nao definido",
                    timestamp,
                    timestamp
            );
            devices.put(deviceId, device);
        } else {
            device.setLastSeen(timestamp);
        }

        return device;
    }

    public Collection<Device> findAll() {
        return devices.values();
    }

    public Device findById(UUID id) {
        return devices.get(id);
    }

    private String normalizeMac(String mac) {
        return mac.trim().toUpperCase();
    }
}
