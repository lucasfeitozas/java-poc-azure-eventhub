package com.example.eventhub.consumidor.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "azure.eventhubs")
public record EventHubProperties(
        @NotBlank String connectionString,
        @NotBlank String eventHubName
) {
}
