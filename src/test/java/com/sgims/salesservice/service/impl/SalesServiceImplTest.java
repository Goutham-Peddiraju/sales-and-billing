package com.sgims.salesservice.service.impl;

import com.sgims.salesservice.dto.request.ReduceStockRequest;
import com.sgims.salesservice.dto.request.SaleCreateRequest;
import com.sgims.salesservice.dto.request.SaleItemRequest;
import com.sgims.salesservice.dto.response.ProductStockResponse;
import com.sgims.salesservice.dto.response.SaleResponse;
import com.sgims.salesservice.entity.PaymentMethod;
import com.sgims.salesservice.entity.PaymentStatus;
import com.sgims.salesservice.entity.Sale;
import com.sgims.salesservice.kafka.producer.SalesProducer;
import com.sgims.salesservice.mapper.SaleMapper;
import com.sgims.salesservice.feign.ProductFeignClient;
import com.sgims.salesservice.repository.SaleRepository;
import com.sgims.salesservice.util.GSTCalculator;
import com.sgims.salesservice.util.InvoiceGenerator;
import com.sgims.salesservice.validation.SaleRequestValidator;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SalesServiceImplTest {

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private ProductFeignClient productFeignClient;

    @Mock
    private SalesProducer salesProducer;

    @InjectMocks
    private SalesServiceImpl salesService;

    private final SaleMapper saleMapper = new SaleMapper();
    private final GSTCalculator gstCalculator = new GSTCalculator();
    private final InvoiceGenerator invoiceGenerator = new InvoiceGenerator();
    private final SaleRequestValidator saleRequestValidator = new SaleRequestValidator();

    @Test
    void shouldCreateSaleAndPublishEvent() {
        salesService = new SalesServiceImpl(saleRepository, productFeignClient, salesProducer,
                saleMapper, gstCalculator, invoiceGenerator, saleRequestValidator);

        when(productFeignClient.checkStock(10L)).thenReturn(new ProductStockResponse(true, 100, "ok"));
        when(productFeignClient.reduceStock(any(ReduceStockRequest.class))).thenReturn(new ProductStockResponse(true, 98, "reduced"));
        when(saleRepository.save(any(Sale.class))).thenAnswer(invocation -> {
            Sale sale = invocation.getArgument(0);
            if (sale.getId() == null) {
                sale.setId(1L);
            }
            if (sale.getCreatedAt() == null) {
                sale.setCreatedAt(LocalDateTime.parse("2026-06-30T10:15:30"));
            }
            return sale;
        });

        SaleResponse response = salesService.createSale(new SaleCreateRequest(
                "Ravi",
                "9999999999",
                "Test Address",
                LocalDate.parse("2026-06-30"),
                PaymentMethod.CASH,
                PaymentStatus.PAID,
                List.of(new SaleItemRequest(10L, "Rice", "BAR-1", 2, new BigDecimal("50.00"), new BigDecimal("5")))
        ));

        assertNotNull(response);
        assertEquals("INV-20260630-000001", response.getInvoiceNumber());
        assertEquals(1, response.getItems().size());
        verify(productFeignClient, times(1)).checkStock(10L);
        verify(productFeignClient, times(1)).reduceStock(any(ReduceStockRequest.class));
        verify(salesProducer, times(1)).publishSaleCompleted(any());
    }
}
