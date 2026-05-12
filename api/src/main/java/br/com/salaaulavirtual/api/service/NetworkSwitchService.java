package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.domain.model.NetworkSwitch;
import br.com.salaaulavirtual.api.repository.NetworkSwitchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NetworkSwitchService {

    private final NetworkSwitchRepository networkSwitchRepository;

    public NetworkSwitchService(NetworkSwitchRepository networkSwitchRepository) {
        this.networkSwitchRepository = networkSwitchRepository;
    }

    @Transactional(readOnly = true)
    public List<NetworkSwitch> findAll() {
        return networkSwitchRepository.findAll();
    }
}
