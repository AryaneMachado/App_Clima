# App Clima

Aplicação Java desktop (Swing) para consulta da previsão do tempo por cidade,
usando o webservice público do INPE/CPTEC (http://servicos.cptec.inpe.br/XML/).

## Funcionalidades

- Busca de cidades por nome.
- Seleção da cidade entre os resultados encontrados.
- Exibição da previsão para os próximos dias: data, condição do tempo
  (sigla traduzida para descrição), temperaturas mínima/máxima e índice UV.
- Ícone representando a condição do tempo de cada dia (sol, nuvem, chuva,
  tempestade, neve, nevoeiro), desenhado em tempo de execução.

## Estrutura do projeto

- `model` - classes de domínio (`Cidade`, `Previsao`, `PrevisaoCidade`,
  `CondicaoTempo`) e o parser XML (`XStreamParser`).
- `model.service` - `WeatherForecastService`, responsável por consumir a API
  do INPE/CPTEC.
- `view` - interface gráfica (`ClimaApp`), o desenho dos ícones
  (`IconeClima`) e o ponto de entrada da aplicação (`Main`).
- `lib` - dependências (XStream e bibliotecas auxiliares).

## Pré-requisitos

- JDK 17 ou superior.
- Eclipse (ou outra IDE com suporte a projetos modulares Java) para importar
  o projeto, ou apenas o JDK para compilar via linha de comando.

## Como executar

### Pelo Eclipse

1. Importar o projeto (`File > Import > Existing Projects into Workspace`).
2. Executar a classe `view.Main` como Java Application.

### Pela linha de comando

A partir da raiz do projeto:

```bash
mkdir -p bin
javac -d bin --module-path lib/xstream-1.4.19.jar -cp "lib/xstream/*" $(find src -name "*.java")
java --module-path "bin;lib/xstream-1.4.19.jar" -cp "lib/xstream/*" -m App_Clima/view.Main
```

No Windows (PowerShell), troque o `;` do `--module-path` conforme o
separador padrão do sistema, que já é o ponto e vírgula.

## Observações sobre a API

A API do INPE/CPTEC trabalha em ISO-8859-1, tanto para os parâmetros de
busca quanto para o XML de resposta. Por isso, nomes de cidade com acento
são tratados com esse charset em `WeatherForecastService`.
