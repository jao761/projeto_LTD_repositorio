package br.com.salaaulavirtual.api.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "switch_port")
public class SwitchPort {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "switch_id", nullable = false)
    private NetworkSwitch networkSwitch;

    @Column(name = "port_number", nullable = false)
    private Integer portNumber;

    public SwitchPort() {
    }

    public SwitchPort(Long id, NetworkSwitch networkSwitch, Integer portNumber) {
        this.id = id;
        this.networkSwitch = networkSwitch;
        this.portNumber = portNumber;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public NetworkSwitch getNetworkSwitch() {
        return networkSwitch;
    }

    public void setNetworkSwitch(NetworkSwitch networkSwitch) {
        this.networkSwitch = networkSwitch;
    }

    public Integer getPortNumber() {
        return portNumber;
    }

    public void setPortNumber(Integer portNumber) {
        this.portNumber = portNumber;
    }
}
