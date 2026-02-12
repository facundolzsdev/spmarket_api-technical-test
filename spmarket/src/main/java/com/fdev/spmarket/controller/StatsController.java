package com.fdev.spmarket.controller;

import com.fdev.spmarket.model.dto.ProductSalesDTO;
import com.fdev.spmarket.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@Validated
@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService service;

    @GetMapping("/query/most-sold")
    public ResponseEntity<ProductSalesDTO> getMostSoldProductWithQuery() {
        ProductSalesDTO result = service.getMostSoldProductWithQuery();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/streams/most-sold")
    public ResponseEntity<ProductSalesDTO> getMostSoldProductWithStreams() {
        ProductSalesDTO product = service.getMostSoldProductWithStreams();
        return ResponseEntity.ok(product);
    }

}
