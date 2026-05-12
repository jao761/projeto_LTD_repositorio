import pandas as pd
from sklearn.ensemble import IsolationForest
import os
import shutil

# ============================
# CONFIGURAÇÕES
# ============================
CONFIG = {
    "file_path": "monitoramento.json",
    "output_file": "alertas.json",
    "contamination": 0.05,
    "random_state": 42
}

# ============================
# PIPELINE DE DADOS E IA
# ============================

def load_data(file_path: str) -> pd.DataFrame:
    return pd.read_json(file_path, lines=True)

def apply_business_rules(df: pd.DataFrame) -> pd.Series:
    latencia = pd.to_numeric(df.get('latencia_ms', 0), errors='coerce').fillna(0)
    jitter   = pd.to_numeric(df.get('jitter_ms', 0), errors='coerce').fillna(0)
    perda    = pd.to_numeric(df.get('perda_pacotes_percentual', 0), errors='coerce').fillna(0)
    return (latencia > 100) | (jitter > 50) | (perda > 10)

def run_anomaly_detection(df: pd.DataFrame, features: list) -> pd.DataFrame:
    df_model = df[features].fillna(0)
    model = IsolationForest(
        contamination=CONFIG["contamination"],
        random_state=CONFIG["random_state"]
    )
    df['ml_score']    = model.fit(df_model).decision_function(df_model)
    df['ml_anomalia'] = model.predict(df_model) == -1
    return df

def classify_severity(score: float) -> str:
    if score < -0.1:  return "CRITICO"
    if score < -0.05: return "ALTO"
    return "MEDIO"

def transform_for_output(anomalias: pd.DataFrame) -> pd.DataFrame:
    output = anomalias.copy()

    for col in ['latencia_ms', 'jitter_ms', 'perda_pacotes_percentual', 'ml_score']:
        if col in output.columns:
            output[col] = output[col].round(2)

    for col in ['alerta_regra', 'ml_anomalia', 'alerta_final']:
        if col in output.columns:
            output[col] = output[col].map({True: "SIM", False: "NAO"})

    if 'ml_score' in output.columns:
        output['severidade'] = output['ml_score'].apply(classify_severity)

    col_map = {
        'timestamp':                'timestamp',
        'ip':                       'ip',
        'mac':                      'mac',
        'status':                   'status',
        'latencia_ms':              'latencia_ms',
        'jitter_ms':                'jitter_ms',
        'perda_pacotes_percentual': 'perda_pacotes_pct',
        'alerta_regra':             'alerta_por_regra',
        'ml_anomalia':              'alerta_por_ia',
        'ml_score':                 'score_ia',
        'severidade':               'severidade',
    }
    cols_presentes = [c for c in col_map if c in output.columns]
    return output[cols_presentes].rename(columns=col_map)

def save_output(df_output: pd.DataFrame, path: str):
    if os.path.isdir(path):
        shutil.rmtree(path)
        print(f"[!] '{path}' existia como pasta — removido.")

    df_output.to_json(
        path,
        orient="records",
        indent=4,
        force_ascii=False,
        date_format="iso"
    )

# ============================
# EXECUÇÃO PRINCIPAL
# ============================

def main():
    print("Iniciando pipeline de detecção de anomalias...")

    if not os.path.exists(CONFIG["file_path"]):
        print(f"[ERRO] Arquivo '{CONFIG['file_path']}' não encontrado.")
        return

    df = load_data(CONFIG["file_path"])

    if df.empty:
        print("[AVISO] Arquivo vazio. Aguardando dados...")
        return

    df['alerta_regra'] = apply_business_rules(df)

    features_ia = ['latencia_ms', 'jitter_ms', 'perda_pacotes_percentual',
                   'pacotes_enviados', 'pacotes_recebidos']
    df = run_anomaly_detection(df, features=features_ia)

    df['alerta_final'] = df['alerta_regra'] | df['ml_anomalia']

    anomalias = df[df['alerta_final']]

    print(f"\nProcessamento concluído. {len(df)} registros analisados.")
    print(f"Total de anomalias detectadas: {len(anomalias)}")

    if not anomalias.empty:
        print(f"Salvando alertas em '{CONFIG['output_file']}'...")
        output_df = transform_for_output(anomalias)
        save_output(output_df, CONFIG["output_file"])
        print(f"Sucesso: alertas.json salvo em '{CONFIG['output_file']}'.")
    else:
        print("Nenhuma anomalia encontrada neste ciclo.")

if __name__ == "__main__":
    main()