package com.fdev.spmarket.service;

import com.fdev.spmarket.exception.*;
import com.fdev.spmarket.mapper.SaleMapper;
import com.fdev.spmarket.model.domain.*;
import com.fdev.spmarket.model.dto.CreateSaleDTO;
import com.fdev.spmarket.model.dto.SaleResponseDTO;
import com.fdev.spmarket.model.enums.SaleState;
import com.fdev.spmarket.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final StoreRepository storeRepository;

    private final SaleMapper saleMapper;

    public SaleResponseDTO create(CreateSaleDTO dto) {
        log.info("Creating sale for store ID: {}", dto.storeId());

        // Validate and retrieve store
        Store store = storeRepository.findById(dto.storeId())
                .orElseThrow(() -> new ResourceNotFoundException("Store", dto.storeId()));

        // Create base sale
        Sale sale = saleMapper.toEntity(dto);
        sale.setStore(store);

        // Process items
        Set<SaleDetail> details = processSaleItems(dto.items(), sale);
        sale.setDetails(details);

        // Validate that there are items
        if (details.isEmpty()) {
            throw new BusinessException("The sale must contain at least one product");
        }

        // Save (cascade saves sale + details)
        Sale savedSale = saleRepository.save(sale);
        log.info("Sale successfully created with ID: {}", savedSale.getId());

        return saleMapper.toResponseDTO(savedSale);
    }

    public SaleResponseDTO voidSale(Long id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale", id));

        if (sale.getState() == SaleState.VOIDED) {
            throw new BusinessException("The sale has already been voided!");
        }

        sale.setState(SaleState.VOIDED);
        restoreStock(sale);

        Sale updated = saleRepository.save(sale);
        log.info("Sale ID: {} voided", id);

        return saleMapper.toResponseDTO(updated);
    }

    public void delete(Long id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale", id));

        // Allow deletion only for avoided sales
        if (sale.getState() != SaleState.VOIDED) {
            throw new BusinessException("You can only delete voided sales");
        }

        saleRepository.delete(sale);
        log.info("Voided sale ID: {} permanently deleted", id);
    }

    public SaleResponseDTO findById(Long id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale", id));
        return saleMapper.toResponseDTO(sale);
    }

    public List<SaleResponseDTO> findAll() {
        return saleRepository.findAll().stream()
                .map(saleMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Converts DTO items into SaleDetail entities, validating stock levels and updating inventory.
     * Delegates to {@link #createSaleDetail(CreateSaleDTO.SaleItemDTO, Sale)} to process each item individually.
     * * @param items The set of item DTOs to be processed.
     *
     * @param sale The sale entity associated with these items.
     * @return A set of processed SaleDetail entities.
     */
    private Set<SaleDetail> processSaleItems(Set<CreateSaleDTO.SaleItemDTO> items, Sale sale) {
        return items.stream()
                .map(item -> createSaleDetail(item, sale))
                .collect(Collectors.toSet());
    }

    /**
     * Creates an individual SaleDetail: retrieves the product, validates stock availability,
     * decrements inventory, and assigns the current product price.
     * * @param item The DTO containing item details.
     *
     * @param sale The sale entity to associate with this detail.
     * @return The populated SaleDetail entity.
     * @throws ResourceNotFoundException  if the product does not exist.
     * @throws InsufficientStockException if the requested quantity exceeds available stock.
     */
    private SaleDetail createSaleDetail(CreateSaleDTO.SaleItemDTO item, Sale sale) {
        // Find product
        Product product = productRepository.findById(item.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", item.productId()));

        // Validate sufficient stock
        if (product.getStock() < item.productQuantity()) {
            throw new InsufficientStockException(
                    String.format("Insufficient stock for '%s'. Available: %d, requested: %d",
                            product.getName(), product.getStock(), item.productQuantity()));
        }

        // Update stock
        product.setStock(product.getStock() - item.productQuantity());
        productRepository.save(product);

        // Create Detail
        SaleDetail detail = new SaleDetail();
        detail.setProduct(product);
        detail.setProductPrice(product.getPrice());
        detail.setProductQuantity(item.productQuantity());
        detail.setSale(sale);

        log.debug("Detail: Product '{}' x{} ${}",
                product.getName(), item.productQuantity(), product.getPrice());

        return detail;
    }

    /**
     * Restores product stock levels when a sale is voided.
     * Increases the inventory for each product based on the original quantity sold.
     * * @param sale The sale entity being canceled.
     */
    private void restoreStock(Sale sale) {
        if (sale.getDetails() != null) {
            sale.getDetails().forEach(detail -> {
                Product product = detail.getProduct();
                product.setStock(product.getStock() + detail.getProductQuantity());
                productRepository.save(product);
                log.debug("Stock restored: Product '{}' +{} units",
                        product.getName(), detail.getProductQuantity());
            });
        }
    }

}
