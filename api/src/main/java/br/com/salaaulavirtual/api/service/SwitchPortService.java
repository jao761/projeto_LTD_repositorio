package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.model.SwitchPort;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;

@Service
public class SwitchPortService {

    private final List<SwitchPort> switchPorts = new CopyOnWriteArrayList<>();

    public List<SwitchPort> findAll() {
        return new ArrayList<>(switchPorts);
    }
}
