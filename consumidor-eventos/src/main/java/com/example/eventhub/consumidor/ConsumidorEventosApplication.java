package com.example.eventhub.consumidor;

import com.example.eventhub.consumidor.config.EventHubProperties;
import com.example.eventhub.consumidor.config.StorageProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({EventHubProperties.class, StorageProperties.class})
public class ConsumidorEventosApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConsumidorEventosApplication.class, args);
    }
}
