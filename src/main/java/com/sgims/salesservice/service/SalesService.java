package com.sgims.salesservice.service;

import com.sgims.salesservice.dto.request.SaleCreateRequest;
import com.sgims.salesservice.dto.response.InvoiceResponse;
import com.sgims.salesservice.dto.response.SaleResponse;
import com.sgims.salesservice.dto.response.SalesReportResponse;
import java.time.LocalDate;
import java.util.List;

public interface SalesService {

    SaleResponse createSale(SaleCreateRequest request);

    List<SaleResponse> getAllSales();

    SaleResponse getSaleById(Long id);

    List<SaleResponse> getSalesByDate(LocalDate date);

    List<SaleResponse> getTodaySales();

    void deleteSale(Long id);

    InvoiceResponse generateInvoice(Long saleId);

    SalesReportResponse getSalesReport(LocalDate from, LocalDate to);
}
