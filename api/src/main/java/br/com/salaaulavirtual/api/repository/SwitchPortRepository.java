package br.com.salaaulavirtual.api.repository;

import br.com.salaaulavirtual.api.domain.model.SwitchPort;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SwitchPortRepository extends JpaRepository<SwitchPort, Long> {
}
