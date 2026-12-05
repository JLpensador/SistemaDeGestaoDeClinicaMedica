#!/usr/bin/env bash
# Uso: ./executar.sh [ClasseMain]   (padrão: br.com.clinica.Main)
cd "$(dirname "$0")"
if [ -f .env ]; then set -a; source .env; set +a; else echo "Crie o arquivo .env (copie de .env.example)"; exit 1; fi
mvn -q compile exec:java -Dexec.mainClass="${1:-br.com.clinica.Main}"
