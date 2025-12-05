package com.example.eventhub.consumidor.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "azure.storage")
public record StorageProperties(
        @NotBlank String connectionString,
        @NotBlank String containerName
) {
}
