import json
import os
from datetime import datetime, timezone
from decimal import Decimal, ROUND_HALF_UP


def processar_valor(valor_bruto: str):
    clean_value = valor_bruto.strip()

    if clean_value.startswith("S-"):
        return clean_value[2:]

    elif clean_value.startswith("N-"):
        # Substitui vírgula por ponto
        normalizado = clean_value[2:].replace(",", ".")
        # Equivalente exato ao BigDecimal(normalized).setScale(2, RoundingMode.HALF_UP)
        bd = Decimal(normalizado).quantize(Decimal('0.01'), rounding=ROUND_HALF_UP)
        # O Java retornava toPlainString(), mantemos como string no JSON final
        return str(bd)

    elif clean_value.startswith("D-"):
        raw_date = clean_value[2:]
        # Substitui o Z por +00:00 para o Python interpretar o timezone corretamente
        dt = datetime.fromisoformat(raw_date.replace("Z", "+00:00"))
        # Equivalente ao Instant.toEpochMilli()
        return int(dt.timestamp() * 1000)

    else:
        return clean_value


def processar_pipeline_local(input_path: str, output_path: str, columns: str):
    colunas_lista = [col.strip() for col in columns.split(",")]

    # Adiciona a extensão jsonl se não tiver, espelhando o .withSuffix(".jsonl") do Beam
    if not output_path.endswith('.jsonl'):
        output_path += '.jsonl'

    print(f"Iniciando leitura: {input_path}")
    print(f"Arquivo de saída: {output_path}")

    linhas_processadas = 0

    # Lendo linha a linha para não carregar o arquivo inteiro na memória (ótimo pros arquivos de 5GB e 10GB)
    with open(input_path, 'r', encoding='utf-8') as infile, \
            open(output_path, 'w', encoding='utf-8') as outfile:

        for linha in infile:
            if not linha.strip():
                continue

            valores = linha.strip().split(",")
            json_dict = {}

            try:
                for i, col_name in enumerate(colunas_lista):
                    if i < len(valores) and valores[i] is not None:
                        json_dict[col_name] = processar_valor(valores[i])

                # Grava no formato JSONL (sem quebra de linha no meio do JSON)
                outfile.write(json.dumps(json_dict, ensure_ascii=False) + "\n")
                linhas_processadas += 1

            except Exception as e:
                # Simulando o LOG.error do seu código
                print(f"Erro ao processar a linha: '{linha.strip()}'. Erro: {e}")

    print(f"Processamento concluído! {linhas_processadas} linhas salvas.")


if __name__ == "__main__":
    # --- CONFIGURAÇÃO DOS CAMINHOS DO WINDOWS ---
    # Use o 'r' na frente da string para o Windows não reclamar das barras invertidas
    caminho_entrada = r"C:\Users\paulo\DEV\scripts\input\dataset_5GB.csv"
    caminho_saida = r"C:\Users\paulo\DEV\scripts\result\dataset_5GB.jsonl"

    # As mesmas colunas que usamos no teste do Dataflow
    colunas_str = "Nome,Num1,Data1,Cidade,Num2,Ativo,Data2,Num3,TipoA,Num4,Data3"

    # Executa o pipeline local
    import time

    inicio = time.time()

    processar_pipeline_local(caminho_entrada, caminho_saida, colunas_str)

    fim = time.time()
    print(f"Tempo total de execução local: {fim - inicio:.2f} segundos")