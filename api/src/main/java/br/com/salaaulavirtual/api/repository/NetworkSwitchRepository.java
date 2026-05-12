package br.com.salaaulavirtual.api.repository;

import br.com.salaaulavirtual.api.domain.model.NetworkSwitch;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NetworkSwitchRepository extends JpaRepository<NetworkSwitch, Long> {
}
