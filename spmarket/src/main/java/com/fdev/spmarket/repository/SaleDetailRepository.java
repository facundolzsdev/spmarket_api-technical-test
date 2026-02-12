package com.fdev.spmarket.repository;

import com.fdev.spmarket.model.domain.SaleDetail;
import com.fdev.spmarket.model.dto.ProductSalesDTO;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaleDetailRepository extends JpaRepository<SaleDetail, Long> {

    /**
     * Native SQL query to retrieve the best-selling product based on the highest total quantity sold.
     * Filters exclusively for 'REGISTERED' sales and excludes 'VOIDED' transactions.
     * * @return A {@link ProductSalesDTO} containing the top-performing product's data.
     */
    @Query(value = """
            SELECT p.id as productId, 
                   p.name as productName, 
                   SUM(sd.product_quantity) as totalSold,
                   p.price as price
            FROM sale_details sd
            JOIN products p ON sd.product_id = p.id
            JOIN sales s ON sd.sale_id = s.id
            WHERE s.state = 'REGISTERED'
            GROUP BY p.id, p.name, p.price
            ORDER BY totalSold DESC
            LIMIT 1
            """, nativeQuery = true)
    ProductSalesDTO findMostSoldProduct();
}