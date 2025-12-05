package com.example.eventhub.produtor;

import com.example.eventhub.produtor.config.EventHubProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(EventHubProperties.class)
public class ProdutorEventosApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProdutorEventosApplication.class, args);
    }
}
