package com.fdev.spmarket.service;

import com.fdev.spmarket.exception.BusinessException;
import com.fdev.spmarket.model.domain.*;
import com.fdev.spmarket.model.dto.ProductSalesDTO;
import com.fdev.spmarket.model.enums.SaleState;
import com.fdev.spmarket.repository.SaleDetailRepository;
import com.fdev.spmarket.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final SaleRepository saleRepository;
    private final SaleDetailRepository saleDetailRepository;

    /**
     * Calculates the best-selling product using an optimized native database query.
     * * @return A ProductSalesDTO representing the product with the highest sales volume.
     */
    public ProductSalesDTO getMostSoldProductWithQuery() {
        ProductSalesDTO result = saleDetailRepository.findMostSoldProduct();
        if (result == null) {
            throw new BusinessException("There are no registered sales to calculate statistics");
        }
        return result;
    }

    /**
     * Calculates the best-selling product using Java Streams:
     * groups records by product and sums the total quantities sold.
     * * @return A ProductSalesDTO representing the product with the highest sales volume.
     */
    public ProductSalesDTO getMostSoldProductWithStreams() {
        // find only REGISTERED sales, excluding AVOIDED ones
        List<Sale> registeredSales = saleRepository.findByState(SaleState.REGISTERED);

        if (registeredSales.isEmpty()) {
            throw new BusinessException("There are no registered sales to calculate statistics");
        }

        // Process with Streams
        Map<Product, Long> productSales = registeredSales.stream()
                .flatMap(sale -> sale.getDetails().stream())
                .collect(Collectors.groupingBy(
                        SaleDetail::getProduct,
                        Collectors.summingLong(SaleDetail::getProductQuantity)
                ));

        // Find the product with the most sales
        return productSales.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(this::mapToDTO)
                .orElseThrow(() -> new BusinessException("There are no registered sales"));
    }

    /**
     * Maps a {@code Map.Entry<Product, Long>} to a {@code ProductSalesDTO}.
     * Extracts the product's ID, name, and price, along with the total quantity sold.
     * * @param entry The map entry where the key is the Product and the value is the total quantity.
     *
     * @return A DTO containing the aggregated sales data for the product.
     */
    private ProductSalesDTO mapToDTO(Map.Entry<Product, Long> entry) {
        Product product = entry.getKey();
        return new ProductSalesDTO(
                product.getId(),
                product.getName(),
                entry.getValue(),
                product.getPrice()
        );
    }
}