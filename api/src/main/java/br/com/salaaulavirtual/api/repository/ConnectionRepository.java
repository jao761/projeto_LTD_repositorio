package br.com.salaaulavirtual.api.repository;

import br.com.salaaulavirtual.api.domain.model.Connection;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConnectionRepository extends JpaRepository<Connection, Long> {
}
