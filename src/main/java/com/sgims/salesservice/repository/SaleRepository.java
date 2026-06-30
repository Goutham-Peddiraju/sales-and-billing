package com.sgims.salesservice.repository;

import com.sgims.salesservice.entity.Sale;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    List<Sale> findBySaleDate(LocalDate saleDate);

    List<Sale> findBySaleDateBetween(LocalDate from, LocalDate to);

    Optional<Sale> findByInvoiceNumber(String invoiceNumber);
}
