package br.com.salaaulavirtual.api.service;

import br.com.salaaulavirtual.api.domain.model.SwitchPort;
import br.com.salaaulavirtual.api.repository.SwitchPortRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SwitchPortService {

    private final SwitchPortRepository switchPortRepository;

    public SwitchPortService(SwitchPortRepository switchPortRepository) {
        this.switchPortRepository = switchPortRepository;
    }

    @Transactional(readOnly = true)
    public List<SwitchPort> findAll() {
        return switchPortRepository.findAll();
    }
}
