package com.fdev.spmarket.repository;

import com.fdev.spmarket.model.domain.Sale;
import com.fdev.spmarket.model.enums.SaleState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {

    List<Sale> findByState(SaleState state);

}
