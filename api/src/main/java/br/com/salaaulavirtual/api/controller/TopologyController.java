package br.com.salaaulavirtual.api.controller;

import br.com.salaaulavirtual.api.domain.model.Connection;
import br.com.salaaulavirtual.api.domain.model.NetworkSwitch;
import br.com.salaaulavirtual.api.domain.model.SwitchPort;
import br.com.salaaulavirtual.api.service.ConnectionService;
import br.com.salaaulavirtual.api.service.NetworkSwitchService;
import br.com.salaaulavirtual.api.service.SwitchPortService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/topology")
public class TopologyController {

    private final NetworkSwitchService networkSwitchService;
    private final SwitchPortService switchPortService;
    private final ConnectionService connectionService;

    public TopologyController(NetworkSwitchService networkSwitchService, SwitchPortService switchPortService,
                              ConnectionService connectionService) {
        this.networkSwitchService = networkSwitchService;
        this.switchPortService = switchPortService;
        this.connectionService = connectionService;
    }

    @GetMapping("/switches")
    public List<NetworkSwitch> listSwitches() {
        return networkSwitchService.findAll();
    }

    @GetMapping("/ports")
    public List<SwitchPort> listPorts() {
        return switchPortService.findAll();
    }

    @GetMapping("/connections")
    public List<Connection> listConnections() {
        return connectionService.findAll();
    }
}
