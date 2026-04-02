package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.model.NetworkSwitch;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;

@Service
public class NetworkSwitchService {

    private final List<NetworkSwitch> switches = new CopyOnWriteArrayList<>();

    public List<NetworkSwitch> findAll() {
        return new ArrayList<>(switches);
    }
}
