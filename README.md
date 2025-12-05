# PoC de Mensageria Assíncrona com Azure Event Hubs (Java 21 + Spring Boot 3)

> Publish/subscribe de `Produto` usando Event Hubs, com API REST produtora e consumidor com checkpoints em Blob Storage.

## Visão geral
- **Stack**: Java 21, Spring Boot 3, Maven 3.9+
- **Serviços Azure**: Event Hubs para mensageria e Storage Account para checkpoints (detalhes em `GUIA_AZURE.md`).
- **Módulos**
  - `produto-model`: record compartilhado do domínio.
  - `produtor-eventos`: expõe `POST /api/produtos` e publica o JSON recebido.
  - `consumidor-eventos`: usa `EventProcessorClient` para consumir e salvar checkpoints.

## Pré-requisitos rápidos
| Ferramenta | Versão |
| ---------- | ------ |
| Java       | 21     |
| Maven      | 3.9+   |
| Conta Azure| Permissão para criar Event Hubs e Storage Account |

## Configuração do ambiente
1. Preencha o arquivo `.env` (não versionado) com suas credenciais.
2. Cada variável controla um ponto sensível da integração:

| Variável | Descrição |
| -------- | --------- |
| `AZURE_EVENTHUB_CONNECTION_STRING` | Connection string do Event Hub com permissões de envio e consumo. |
| `AZURE_EVENTHUB_NAME` | Nome do Event Hub onde os eventos serão publicados. |
| `AZURE_STORAGE_CONNECTION_STRING` | Connection string da Storage Account usada para checkpoints. |
| `AZURE_STORAGE_CONTAINER_NAME` | Nome do container de blobs para armazenar checkpoints. |

3. Carregue as variáveis antes de iniciar os módulos:

```bash
set -a          # exporta todas as variáveis definidas a seguir
source .env
set +a
```

> O `.gitignore` garante que o `.env` e demais artefatos locais não sejam enviados ao repositório.

## Build do projeto
```bash
mvn clean package
```

## Execução local
Use terminais separados, após carregar o `.env`:

```bash
# Produtor (porta 8080)
mvn -pl produtor-eventos -am spring-boot:run

# Consumidor (usa EventProcessorClient)
mvn -pl consumidor-eventos -am spring-boot:run
```

> `-am` / `--also-make` garante que o Maven construa dependências como `produto-model` antes de subir cada módulo.

## Testando o fluxo
```bash
curl -X POST http://localhost:8080/api/produtos \
  -H "Content-Type: application/json" \
  -d '{"id":1,"nome":"Cafeteira","preco":199.90}'
```

O produtor confirma o envio e o consumidor gera logs semelhantes a:

```
Produto recebido: Produto[id=1, nome=Cafeteira, preco=199.90] | partição=0 offset=1234
```

## Observações adicionais
- Altere `server.port` em `produtor-eventos/src/main/resources/application.yml` se 8080 já estiver em uso.
- Consulte `GUIA_AZURE.md` para provisionamento dos recursos necessários no Azure.
