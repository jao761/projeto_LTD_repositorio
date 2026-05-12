# Projeto Sala de Aula Virtual - Monitoramento de Rede

O projeto conecta tres camadas:

- `server-local-client`: coleta IP, MAC, latencia, jitter, perda e status na rede local.
- `api`: recebe os lotes, grava no PostgreSQL e orquestra a deteccao de anomalias.
- `ml/fase-isolation`: executa o modelo `IsolationForest` com os dados preparados pela API.

## Estrutura

```text
projeto_sala_aula_virtual/
|-- api/
|-- ml/
|   `-- fase-isolation/
|-- server-local-client/
|   |-- backup/
|   `-- monitoramento/
`-- README.md
```

## Fluxo ponta a ponta

1. O agente local roda `server-local-client/monitoramento/monitor.py`.
2. O script envia um lote JSON para `POST /api/monitoring/batch`.
3. A API grava `device`, `device_identity` e `device_metrics`.
4. Antes de chamar o modelo, a API aplica uma etapa ETL e remove os registros `offline`.
5. A API escreve `ml/fase-isolation/monitoramento.json`, executa `detector-anomalias.py` e le `alertas.json`.
6. O resultado enriquecido fica salvo em `anomaly_analysis_history`, junto com os dados originais da coleta.

## Endpoints principais

- `POST /api/monitoring`
- `POST /api/monitoring/batch`
- `POST /api/monitoring/anomalies/process`
- `GET /api/monitoring/health`

## Variaveis de ambiente

### Cliente local

- `MONITORING_API_URL`: padrao `http://localhost:8080/api/monitoring/batch`
- `MONITORING_API_TOKEN`: token opcional para `Authorization`
- `MONITORING_IFACE`: interface usada pelo Scapy
- `MONITORING_INTERVAL`: intervalo entre coletas
- `MONITORING_PING_COUNT`: quantidade de pacotes por host
- `MONITORING_WORKERS`: paralelismo do ping

### API

- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `ANOMALY_DETECTOR_DIR`: padrao `../ml/fase-isolation`
- `ANOMALY_DETECTOR_PYTHON`: comando Python usado para rodar o detector

## Banco de dados

`device_metrics` agora tambem armazena:

- `sent_packets`
- `received_packets`

Nova tabela:

- `anomaly_analysis_history`: guarda os dados antigos da coleta com IP, MAC, flags de anomalia, score do modelo, severidade e horario de processamento.

## Como executar

1. Suba o banco usado pela API.
2. Inicie a API Spring dentro de `api`.
3. Garanta que o Python configurado na API consiga executar `ml/fase-isolation/detector-anomalias.py`.
4. Rode o cliente local:

```bash
python server-local-client/monitoramento/monitor.py
```

Se a API estiver indisponivel, o cliente continua salvando backup local em `server-local-client/backup/monitoramento.json`.
