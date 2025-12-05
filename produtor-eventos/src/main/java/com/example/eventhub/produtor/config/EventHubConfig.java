package com.example.eventhub.produtor.config;

import com.azure.messaging.eventhubs.EventHubClientBuilder;
import com.azure.messaging.eventhubs.EventHubProducerClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventHubConfig {

    @Bean(destroyMethod = "close")
    EventHubProducerClient eventHubProducerClient(EventHubProperties properties) {
        return new EventHubClientBuilder()
                .connectionString(properties.connectionString(), properties.eventHubName())
                .buildProducerClient();
    }
}
