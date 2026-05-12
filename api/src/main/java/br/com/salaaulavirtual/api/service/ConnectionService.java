package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.domain.model.Connection;
import br.com.salaaulavirtual.api.repository.ConnectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConnectionService {

    private final ConnectionRepository connectionRepository;

    public ConnectionService(ConnectionRepository connectionRepository) {
        this.connectionRepository = connectionRepository;
    }

    @Transactional(readOnly = true)
    public List<Connection> findAll() {
        return connectionRepository.findAll();
    }
}
