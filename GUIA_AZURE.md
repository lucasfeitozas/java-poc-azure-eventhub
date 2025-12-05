# Guia rápido Azure Event Hubs + Storage

## Pré-requisitos
- Azure CLI instalado e autenticado (`az login`)
- Subscription configurada (`az account set --subscription <id-ou-nome>`)

## Provisionamento via CLI
Edite os nomes abaixo conforme preferir e execute:
```bash
RESOURCE_GROUP="rg-eventhub-poc"
LOCATION="eastus"
STORAGE_ACCOUNT="stgeventhubpoc$RANDOM"
CONTAINER_NAME="eventhub-checkpoints"
EVENTHUB_NAMESPACE="eh-namespace-poc$RANDOM"
EVENTHUB_NAME="produtos"
```

1) **Criar Resource Group**
```bash
az group create -n "$RESOURCE_GROUP" -l "$LOCATION"
```

2) **Criar Storage Account + container para checkpoints**
```bash
az storage account create \
  -n "$STORAGE_ACCOUNT" \
  -g "$RESOURCE_GROUP" \
  -l "$LOCATION" \
  --sku Standard_LRS \
  --kind StorageV2

STORAGE_CONNECTION_STRING=$(az storage account show-connection-string -n "$STORAGE_ACCOUNT" -g "$RESOURCE_GROUP" --query connectionString -o tsv)
az storage container create --name "$CONTAINER_NAME" --connection-string "$STORAGE_CONNECTION_STRING"
```

3) **Criar Namespace e Event Hub**
```bash
az eventhubs namespace create -n "$EVENTHUB_NAMESPACE" -g "$RESOURCE_GROUP" -l "$LOCATION" --sku Standard
az eventhubs eventhub create -n "$EVENTHUB_NAME" --namespace-name "$EVENTHUB_NAMESPACE" -g "$RESOURCE_GROUP"
```

4) **Obter connection strings**
```bash
EVENTHUB_CONNECTION_STRING=$(az eventhubs namespace authorization-rule keys list \
  --resource-group "$RESOURCE_GROUP" \
  --namespace-name "$EVENTHUB_NAMESPACE" \
  --name RootManageSharedAccessKey \
  --query primaryConnectionString -o tsv)
```

5) **Exportar variáveis de ambiente para os aplicativos**
```bash
export AZURE_EVENTHUB_CONNECTION_STRING="$EVENTHUB_CONNECTION_STRING"
export AZURE_EVENTHUB_NAME="$EVENTHUB_NAME"
export AZURE_STORAGE_CONNECTION_STRING="$STORAGE_CONNECTION_STRING"
export AZURE_STORAGE_CONTAINER_NAME="$CONTAINER_NAME"
```

## Alternativa via Portal
1. Crie um Resource Group e um Storage Account (tipo StorageV2). No storage, crie um container para checkpoints.
2. Crie um Namespace Event Hubs (SKU Standard) e dentro dele um Event Hub.
3. Copie o Connection String do namespace (Shared access policy `RootManageSharedAccessKey` ou outra com `Send`/`Listen`).
4. Copie o Connection String do Storage Account.
5. Preencha as variáveis acima antes de executar as aplicações.
