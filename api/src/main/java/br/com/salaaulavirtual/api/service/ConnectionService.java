package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.model.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;

@Service
public class ConnectionService {

    private final List<Connection> connections = new CopyOnWriteArrayList<>();

    public List<Connection> findAll() {
        return new ArrayList<>(connections);
    }
}
