package com.example.eventhub.consumidor.config;

import com.azure.messaging.eventhubs.EventData;
import com.azure.messaging.eventhubs.EventHubClientBuilder;
import com.azure.messaging.eventhubs.EventProcessorClient;
import com.azure.messaging.eventhubs.EventProcessorClientBuilder;
import com.azure.messaging.eventhubs.models.ErrorContext;
import com.azure.messaging.eventhubs.models.EventContext;
import com.azure.messaging.eventhubs.checkpointstore.blob.BlobCheckpointStore;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobContainerClientBuilder;
import com.azure.storage.blob.BlobContainerAsyncClient;
import com.example.eventhub.model.Produto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventProcessorConfig {

    private static final Logger logger = LoggerFactory.getLogger(EventProcessorConfig.class);

    private final ObjectMapper objectMapper;

    public EventProcessorConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    BlobContainerAsyncClient blobContainerAsyncClient(StorageProperties storageProperties) {
        BlobContainerClient containerClient = new BlobContainerClientBuilder()
                .connectionString(storageProperties.connectionString())
                .containerName(storageProperties.containerName())
                .buildClient();
        containerClient.createIfNotExists();

        return new BlobContainerClientBuilder()
                .connectionString(storageProperties.connectionString())
                .containerName(storageProperties.containerName())
                .buildAsyncClient();
    }

    @Bean(destroyMethod = "stop")
    EventProcessorClient eventProcessorClient(EventHubProperties eventHubProperties,
                                              BlobContainerAsyncClient blobContainerAsyncClient) {
        return new EventProcessorClientBuilder()
                .connectionString(eventHubProperties.connectionString(), eventHubProperties.eventHubName())
                .consumerGroup(EventHubClientBuilder.DEFAULT_CONSUMER_GROUP_NAME)
                .processEvent(this::onEvent)
                .processError(this::onError)
                .checkpointStore(new BlobCheckpointStore(blobContainerAsyncClient))
                .buildEventProcessorClient();
    }

    @Bean
    ApplicationRunner startProcessor(EventProcessorClient eventProcessorClient) {
        return args -> eventProcessorClient.start();
    }

    private void onEvent(EventContext eventContext) {
        EventData eventData = eventContext.getEventData();
        String payload = eventData.getBodyAsString();
        try {
            Produto produto = objectMapper.readValue(payload, Produto.class);
            logger.info("Produto recebido: {} | partição={} offset={}",
                    produto, eventContext.getPartitionContext().getPartitionId(), eventData.getOffset());
            eventContext.updateCheckpoint();
        } catch (Exception e) {
            logger.error("Erro ao processar evento. Partição={} offset={}", eventContext.getPartitionContext().getPartitionId(), eventData.getOffset(), e);
        }
    }

    private void onError(ErrorContext errorContext) {
        logger.error("Erro no processamento do Event Hub. Partição={}",
                errorContext.getPartitionContext().getPartitionId(), errorContext.getThrowable());
    }
}
