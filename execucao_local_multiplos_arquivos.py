import json
import os
from datetime import datetime, timezone
from decimal import Decimal, ROUND_HALF_UP


def processar_valor(valor_bruto: str):
    clean_value = valor_bruto.strip()

    if clean_value.startswith("S-"):
        return clean_value[2:]

    elif clean_value.startswith("N-"):
        normalizado = clean_value[2:].replace(",", ".")
        bd = Decimal(normalizado).quantize(Decimal('0.01'), rounding=ROUND_HALF_UP)
        return str(bd)

    elif clean_value.startswith("D-"):
        raw_date = clean_value[2:]
        dt = datetime.fromisoformat(raw_date.replace("Z", "+00:00"))
        return int(dt.timestamp() * 1000)

    else:
        return clean_value


def processar_pipeline_local(input_dir: str, output_path: str, columns: str):
    colunas_lista = [col.strip() for col in columns.split(",")]

    if not output_path.endswith('.jsonl'):
        output_path += '.jsonl'

    print(f"Iniciando leitura da pasta: {input_dir}")
    print(f"Arquivo de saída consolidado: {output_path}")

    linhas_processadas = 0
    arquivos_processados = 0

    # Abre o arquivo de saída UMA ÚNICA VEZ para escrita
    with open(output_path, 'w', encoding='utf-8') as outfile:

        # Percorre todos os arquivos dentro da pasta
        for nome_arquivo in os.listdir(input_dir):

            # Pula qualquer arquivo que não seja CSV
            if not nome_arquivo.endswith('.csv'):
                continue

            caminho_arquivo_entrada = os.path.join(input_dir, nome_arquivo)

            # Garante que é um arquivo e não uma subpasta
            if os.path.isfile(caminho_arquivo_entrada):
                print(f"Processando: {nome_arquivo}...")
                arquivos_processados += 1

                # Abre o arquivo CSV da vez para leitura
                with open(caminho_arquivo_entrada, 'r', encoding='utf-8') as infile:
                    for linha in infile:
                        if not linha.strip():
                            continue

                        valores = linha.strip().split(",")
                        json_dict = {}

                        try:
                            for i, col_name in enumerate(colunas_lista):
                                if i < len(valores) and valores[i] is not None:
                                    json_dict[col_name] = processar_valor(valores[i])

                            outfile.write(json.dumps(json_dict, ensure_ascii=False) + "\n")
                            linhas_processadas += 1

                        except Exception as e:
                            print(f"Erro ao processar a linha: '{linha.strip()}'. Erro: {e}")

    print(f"\nProcessamento concluído!")
    print(f"Total de arquivos lidos: {arquivos_processados}")
    print(f"Total de linhas salvas: {linhas_processadas}")


if __name__ == "__main__":
    # --- CONFIGURAÇÃO DOS CAMINHOS DO WINDOWS ---
    # Agora o input_dir aponta para a PASTA onde estão os arquivos
    pasta_entrada = r"C:\Users\paulo\DEV\100Arquivos"

    # O arquivo consolidado de saída
    arquivo_saida = r"C:\Users\paulo\DEV\result\dataset_consolidado_100GB.jsonl"

    colunas_str = "Nome,Num1,Data1,Cidade,Num2,Ativo,Data2,Num3,TipoA,Num4,Data3"

    import time

    inicio = time.time()

    processar_pipeline_local(pasta_entrada, arquivo_saida, colunas_str)

    fim = time.time()
    print(f"Tempo total de execução local: {fim - inicio:.2f} segundos")