package com.example.eventhub.produtor.api;

import com.example.eventhub.model.Produto;
import com.example.eventhub.produtor.service.ProdutoProducerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ProdutoProducerService producerService;

    public ProdutoController(ProdutoProducerService producerService) {
        this.producerService = producerService;
    }

    @PostMapping
    public ResponseEntity<Void> publicarProduto(@Valid @RequestBody Produto produto) {
        producerService.enviarProduto(produto);
        return ResponseEntity.accepted().build();
    }
}
