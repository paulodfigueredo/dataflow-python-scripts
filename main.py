import os


def gerar_arquivos_tcc():
    # A linha base exata que você passou (11 colunas)
    linha_base = """S-Nome,N-10,D-2023-01-01T10:00:00Z,S-Cidade,N-5,S-Ativo,D-2022-12-31T23:59:59Z,N-100,S-TipoA,N-1,D-2020-06-15T08:30:00Z
S-Joao,N-25.5,D-2021-03-10T14:20:00Z,S-Salvador,N-2,S-Sim,D-2021-03-10T14:20:00Z,N-2500.5,S-User,N-0,D-2019-01-01T00:00:00Z
S-Maria,N-30,D-2020-07-21T09:00:00Z,S-SaoPaulo,N-3,S-Nao,D-2020-07-21T09:00:00Z,N-3200,S-Admin,N-1,D-2018-05-20T12:00:00Z
S-Carlos,N-18,D-2022-11-05T18:45:00Z,S-Rio,N-1,S-Sim,D-2022-11-05T18:45:00Z,N-1800.75,S-Guest,N-0,D-2022-01-01T00:00:00Z
S-Ana,N-42,D-2019-02-14T07:10:00Z,S-Curitiba,N-4,S-Sim,D-2019-02-14T07:10:00Z,N-4100,S-User,N-1,D-2017-09-09T15:45:00Z
S-Bruno,N-36,D-2021-08-30T22:00:00Z,S-Fortaleza,N-2,S-Nao,D-2021-08-30T22:00:00Z,N-2900.9,S-User,N-0,D-2016-04-04T04:04:04Z
S-Fernanda,N-27,D-2023-05-01T06:30:00Z,S-BeloHorizonte,N-3,S-Sim,D-2023-05-01T06:30:00Z,N-3500,S-Admin,N-1,D-2020-10-10T10:10:10Z
S-Pedro,N-55,D-2018-12-12T12:12:12Z,S-Manaus,N-5,S-Nao,D-2018-12-12T12:12:12Z,N-5200.3,S-User,N-1,D-2015-07-07T07:07:07Z
S-Juliana,N-22,D-2022-04-18T16:40:00Z,S-Recife,N-1,S-Sim,D-2022-04-18T16:40:00Z,N-2100,S-Guest,N-0,D-2021-01-01T00:00:00Z
S-Rafael,N-39,D-2020-09-09T09:09:09Z,S-Natal,N-4,S-Sim,D-2020-09-09T09:09:09Z,N-3900.99,S-User,N-1,D-2019-03-03T03:03:03Z
S-Lucia,N-48,D-2017-06-06T06:06:06Z,S-Goiania,N-2,S-Nao,D-2017-06-06T06:06:06Z,N-4700,S-Admin,N-1,D-2014-02-02T02:02:02Z
S-Marcos,N-33,D-2021-11-11T11:11:11Z,S-Aracaju,N-3,S-Sim,D-2021-11-11T11:11:11Z,N-3300.1,S-User,N-0,D-2020-08-08T08:08:08Z
S-Carla,N-29,D-2023-02-02T02:02:02Z,S-JoaoPessoa,N-2,S-Sim,D-2023-02-02T02:02:02Z,N-2800,S-Guest,N-1,D-2022-12-12T12:12:12Z
S-Diego,N-41,D-2019-09-19T19:19:19Z,S-Teresina,N-4,S-Nao,D-2019-09-19T19:19:19Z,N-4000,S-User,N-0,D-2018-11-11T11:11:11Z
S-Patricia,N-35,D-2020-01-20T20:20:20Z,S-Florianopolis,N-3,S-Sim,D-2020-01-20T20:20:20Z,N-3600.5,S-Admin,N-1,D-2017-03-03T03:03:03Z
S-Renato,N-26,D-2022-06-06T06:06:06Z,S-PortoVelho,N-1,S-Nao,D-2022-06-06T06:06:06Z,N-2400,S-User,N-0,D-2021-04-04T04:04:04Z
S-Sonia,N-50,D-2016-10-10T10:10:10Z,S-Maceio,N-5,S-Sim,D-2016-10-10T10:10:10Z,N-5000,S-Admin,N-1,D-2013-01-01T00:00:00Z
S-Tiago,N-31,D-2023-07-07T07:07:07Z,S-Vitoria,N-2,S-Nao,D-2023-07-07T07:07:07Z,N-3100,S-User,N-0,D-2022-02-02T02:02:02Z
S-Vanessa,N-44,D-2018-08-08T08:08:08Z,S-CampoGrande,N-4,S-Sim,D-2018-08-08T08:08:08Z,N-4400.4,S-Admin,N-1,D-2016-06-06T06:06:06Z
S-William,N-28,D-2021-12-25T00:00:00Z,S-Roraima,N-2,S-Nao,D-2021-12-25T00:00:00Z,N-2700,S-User,N-0,D-2020-05-05T05:05:05Z
S-Yasmin,N-19,D-2022-03-03T03:03:03Z,S-Amapa,N-1,S-Sim,D-2022-03-03T03:03:03Z,N-1900,S-Guest,N-1,D-2021-01-01T00:00:00Z
S-Zeca,N-60,D-2015-05-05T05:05:05Z,S-Acre,N-5,S-Nao,D-2015-05-05T05:05:05Z,N-6000,S-Admin,N-1,D-2012-12-12T12:12:12Z\n"""
    linha_bytes = linha_base.encode('utf-8')

    # Criando um bloco de ~10MB para acelerar a gravação no disco
    multiplicador_chunk = (10 * 1024 * 1024) // len(linha_bytes)
    chunk = linha_bytes * multiplicador_chunk

    # arquivos = {
    #     # 'dataset_100MB.csv': 10 * 1024 * 1024,
    #     # 'dataset_500MB.csv': 500 * 1024 * 1024,
    #     'dataset_1GB.csv': 1024 * 1024 * 1024
    #     # 'dataset_5GB.csv': 5 * 1024 * 1024 * 1024,
    #     # 'dataset_100GB.csv': 100 * 1024 * 1024 * 1024
    # }

    arquivos = {'..\\100Arquivos\\' + str(a) + '_dataset_1GB.csv': 1024 * 1024 * 1024 for a in range(100)}

    for nome_arquivo, tamanho_alvo in arquivos.items():
        print(f"Gerando {nome_arquivo}...")
        bytes_escritos = 0

        with open(nome_arquivo, 'wb') as f:
            while bytes_escritos < tamanho_alvo:
                restante = tamanho_alvo - bytes_escritos
                if restante < len(chunk):
                    f.write(chunk[:restante])
                    bytes_escritos += restante
                else:
                    f.write(chunk)
                    bytes_escritos += len(chunk)
        print(f"-> {nome_arquivo} concluído!")


if __name__ == "__main__":
    gerar_arquivos_tcc()