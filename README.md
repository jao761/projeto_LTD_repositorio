# Projeto Sala de Aula Virtual - Monitoramento de Rede

Este projeto faz o monitoramento de dispositivos em uma rede local usando `Scapy` e `ping`, registra IP, MAC, status e latência, e pode enviar os dados para uma API.

## Estrutura

```text
projeto_sala_aula_virtual/
|-- dados/
|   `-- monitoramento.json
|-- monitoramento/
|   |-- monitor.py
|   `-- teste_ping.py
|-- .gitignore
|-- README.md
`-- requirements.txt
```

## Requisitos

- Python 3.10 ou superior
- Dependências do arquivo `requirements.txt`
- Permissão para executar varredura ARP e `ping` na rede local

## Instalação

```bash
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
```

## Como executar

Script principal com envio para API e salvamento local:

```bash
python monitoramento/monitor.py
```

Script simples de teste local:

```bash
python monitoramento/teste_ping.py
```

## Configurações principais

No arquivo `monitoramento/monitor.py` você pode alterar:

- `NETWORK`: faixa de rede a ser escaneada
- `API_URL`: endpoint da API para envio das métricas
- `INTERVAL`: intervalo entre ciclos de coleta

## Saída gerada

Os registros são salvos em `dados/monitoramento.json`, um item por linha em formato JSON.

## Tecnologias usadas

- Python
- Scapy
- Requests
- ThreadPoolExecutor

## Observações

- O projeto foi reorganizado para separar scripts de monitoramento e arquivos de saída.
- Se a API não estiver disponível, os dados continuam sendo salvos localmente.
