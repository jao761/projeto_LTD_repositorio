# API de Monitoramento

API Spring Boot com Maven para receber os dados enviados por `monitoramento/monitor.py`.

## Objetivo atual

- Receber lotes em `POST /api/metrics/batch`
- Mapear as entidades do schema PostgreSQL em classes Java
- Manter dados em memoria para testes
- Nao criar conexao com banco nesta etapa

## Stack

- Java 17
- Spring Boot
- Maven

## Endpoint principal

`POST /api/metrics/batch`

Exemplo de payload:

```json
[
  {
    "timestamp": "2026-03-25 10:30:00",
    "ip": "192.168.15.10",
    "mac": "AA:BB:CC:DD:EE:FF",
    "status": "online",
    "latencia_ms": 3.2,
    "jitter_ms": 0.5,
    "perda_pacotes_percentual": 0.0,
    "pacotes_enviados": 4,
    "pacotes_recebidos": 4
  }
]
```

## Observacao

O projeto foi preparado sem repositorios e sem datasource. As classes de `model`, `service` e `controller` ja ficam prontas para a proxima etapa de persistencia.
