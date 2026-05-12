# Usa uma imagem oficial e enxuta do Python
FROM python:3.11-slim

# Define o diretório de trabalho dentro do container
WORKDIR /app

# Copia apenas o arquivo de dependências primeiro (otimiza o cache do Docker)
COPY requirements.txt .

# Instala as bibliotecas sem guardar cache para manter a imagem leve
RUN pip install --no-cache-dir -r requirements.txt

# Copia o resto dos arquivos do projeto para o container
COPY . .

# Comando padrão que será executado quando o container iniciar
CMD ["python", "detector-anomalias.py"]