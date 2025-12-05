package com.example.eventhub.produtor.service;

import com.azure.messaging.eventhubs.EventData;
import com.azure.messaging.eventhubs.EventDataBatch;
import com.azure.messaging.eventhubs.EventHubProducerClient;
import com.example.eventhub.model.Produto;
import com.example.eventhub.produtor.config.EventHubProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdutoProducerServiceTest {

    @Mock
    private EventHubProducerClient producerClient;

    @Mock
    private EventDataBatch eventDataBatch;

    private ProdutoProducerService service;

    @BeforeEach
    void setUp() {
        EventHubProperties properties = new EventHubProperties("Endpoint=sb://fake/;SharedAccessKeyName=key;SharedAccessKey=value", "hub");
        service = new ProdutoProducerService(producerClient, new ObjectMapper(), properties);
    }

    @Test
    void deveSerializarEEnviarProdutoParaEventHub() {
        when(producerClient.createBatch()).thenReturn(eventDataBatch);
        when(eventDataBatch.tryAdd(any())).thenReturn(true);

        Produto produto = new Produto(1L, "Item Teste", new BigDecimal("10.50"));

        service.enviarProduto(produto);

        ArgumentCaptor<EventData> captor = ArgumentCaptor.forClass(EventData.class);
        verify(eventDataBatch).tryAdd(captor.capture());
        verify(producerClient).send(eventDataBatch);

        String payloadEnviado = captor.getValue().getBodyAsString();
        assertThat(payloadEnviado).contains("\"nome\":\"Item Teste\"");
    }
}
