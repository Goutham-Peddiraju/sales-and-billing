package com.sgims.salesservice.mapper;

import com.sgims.salesservice.dto.request.SaleCreateRequest;
import com.sgims.salesservice.dto.request.SaleItemRequest;
import com.sgims.salesservice.dto.response.InvoiceResponse;
import com.sgims.salesservice.dto.response.SaleItemResponse;
import com.sgims.salesservice.dto.response.SaleResponse;
import com.sgims.salesservice.dto.response.SalesReportResponse;
import com.sgims.salesservice.entity.Sale;
import com.sgims.salesservice.entity.SaleItem;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class SaleMapper {

    public Sale toEntity(SaleCreateRequest request) {
        Sale sale = new Sale();
        sale.setCustomerName(request.getCustomerName());
        sale.setCustomerPhone(request.getCustomerPhone());
        sale.setCustomerAddress(request.getCustomerAddress());
        sale.setSaleDate(request.getSaleDate() != null ? request.getSaleDate() : LocalDate.now());
        sale.setPaymentMethod(request.getPaymentMethod());
        sale.setPaymentStatus(request.getPaymentStatus());
        return sale;
    }

    public SaleItem toEntity(SaleItemRequest request) {
        SaleItem item = new SaleItem();
        item.setProductId(request.getProductId());
        item.setProductName(request.getProductName());
        item.setBarcode(request.getBarcode());
        item.setQuantity(request.getQuantity());
        item.setUnitPrice(request.getUnitPrice());
        item.setGstRate(request.getGstRate());
        return item;
    }

    public SaleResponse toResponse(Sale sale) {
        List<SaleItemResponse> items = sale.getItems().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return new SaleResponse(
                sale.getId(),
                sale.getInvoiceNumber(),
                sale.getCustomerName(),
                sale.getCustomerPhone(),
                sale.getCustomerAddress(),
                sale.getSaleDate(),
                sale.getCreatedAt(),
                sale.getSubtotal(),
                sale.getGstAmount(),
                sale.getTotalAmount(),
                sale.getPaymentMethod(),
                sale.getPaymentStatus(),
                items
        );
    }

    public SaleItemResponse toResponse(SaleItem item) {
        return new SaleItemResponse(
                item.getId(),
                item.getProductId(),
                item.getProductName(),
                item.getBarcode(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getGstRate(),
                item.getGstAmount(),
                item.getLineTotal()
        );
    }

    public InvoiceResponse toInvoiceResponse(Sale sale, String invoiceText) {
        return new InvoiceResponse(toResponse(sale), invoiceText);
    }

    public SalesReportResponse toReportResponse(LocalDate from, LocalDate to,
                                                long totalSales, BigDecimal grossSales,
                                                BigDecimal gstCollected) {
        return new SalesReportResponse(from, to, totalSales, grossSales, gstCollected, grossSales.subtract(gstCollected));
    }
}
