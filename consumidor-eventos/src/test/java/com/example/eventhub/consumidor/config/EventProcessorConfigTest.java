package com.example.eventhub.consumidor.config;

import com.azure.messaging.eventhubs.EventData;
import com.azure.messaging.eventhubs.models.EventContext;
import com.azure.messaging.eventhubs.models.PartitionContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventProcessorConfigTest {

    private EventProcessorConfig config;

    @Mock
    private EventContext eventContext;

    @Mock
    private PartitionContext partitionContext;

    @BeforeEach
    void setUp() {
        config = new EventProcessorConfig(new ObjectMapper());
        when(partitionContext.getPartitionId()).thenReturn("0");
        when(eventContext.getPartitionContext()).thenReturn(partitionContext);
    }

    @Test
    void deveFazerCheckpointQuandoEventoValido() {
        EventData eventData = new EventData("{\"id\":1,\"nome\":\"Produto\",\"preco\":99.90}".getBytes());
        when(eventContext.getEventData()).thenReturn(eventData);

        ReflectionTestUtils.invokeMethod(config, "onEvent", eventContext);

        verify(eventContext).updateCheckpoint();
    }

    @Test
    void naoFazCheckpointQuandoJsonInvalido() {
        EventData eventData = new EventData("invalid-json".getBytes());
        when(eventContext.getEventData()).thenReturn(eventData);

        ReflectionTestUtils.invokeMethod(config, "onEvent", eventContext);

        verify(eventContext, never()).updateCheckpoint();
    }
}
