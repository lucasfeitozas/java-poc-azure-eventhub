package com.example.eventhub.produtor.service;

import com.azure.messaging.eventhubs.EventData;
import com.azure.messaging.eventhubs.EventDataBatch;
import com.azure.messaging.eventhubs.EventHubProducerClient;
import com.example.eventhub.model.Produto;
import com.example.eventhub.produtor.config.EventHubProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ProdutoProducerService {

    private static final Logger logger = LoggerFactory.getLogger(ProdutoProducerService.class);

    private final EventHubProducerClient producerClient;
    private final ObjectMapper objectMapper;
    private final EventHubProperties properties;

    public ProdutoProducerService(EventHubProducerClient producerClient, ObjectMapper objectMapper, EventHubProperties properties) {
        this.producerClient = producerClient;
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    public void enviarProduto(Produto produto) {
        try {
            String payload = objectMapper.writeValueAsString(produto);
            EventDataBatch batch = producerClient.createBatch();
            if (!batch.tryAdd(new EventData(payload))) {
                throw new IllegalStateException("Payload do produto excede o tamanho máximo suportado pelo Event Hub.");
            }
            producerClient.send(batch);
            logger.info("Produto enviado para o Event Hub '{}': {}", properties.eventHubName(), payload);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Erro ao serializar o produto para JSON.", e);
        }
    }
}
