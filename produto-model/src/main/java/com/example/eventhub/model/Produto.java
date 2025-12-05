package com.example.eventhub.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Produto(Long id, String nome, BigDecimal preco) {
}
