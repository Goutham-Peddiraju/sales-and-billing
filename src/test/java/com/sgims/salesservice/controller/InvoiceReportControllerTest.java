package com.sgims.salesservice.controller;

import com.sgims.salesservice.dto.response.InvoiceResponse;
import com.sgims.salesservice.dto.response.SaleResponse;
import com.sgims.salesservice.dto.response.SalesReportResponse;
import com.sgims.salesservice.entity.PaymentMethod;
import com.sgims.salesservice.entity.PaymentStatus;
import com.sgims.salesservice.service.SalesService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {InvoiceController.class, ReportController.class})
class InvoiceReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SalesService salesService;

    @Test
    void shouldGetInvoice() throws Exception {
        when(salesService.generateInvoice(1L)).thenReturn(new InvoiceResponse(sampleSaleResponse(), "invoice"));

        mockMvc.perform(get("/invoice/1"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldGetSalesReport() throws Exception {
        when(salesService.getSalesReport(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new SalesReportResponse(LocalDate.parse("2026-06-30"), LocalDate.parse("2026-06-30"), 1, new BigDecimal("105.00"), new BigDecimal("5.00"), new BigDecimal("100.00")));

        mockMvc.perform(get("/reports/summary")
                        .param("from", "2026-06-30")
                        .param("to", "2026-06-30"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldGetTodayReport() throws Exception {
        when(salesService.getSalesReport(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new SalesReportResponse(LocalDate.now(), LocalDate.now(), 1, new BigDecimal("105.00"), new BigDecimal("5.00"), new BigDecimal("100.00")));

        mockMvc.perform(get("/reports/today"))
                .andExpect(status().isOk());
    }

    private SaleResponse sampleSaleResponse() {
        return new SaleResponse(
                1L,
                "INV-20260630-000001",
                "Ravi",
                "9999999999",
                "Test Address",
                LocalDate.parse("2026-06-30"),
                LocalDateTime.parse("2026-06-30T10:15:30"),
                new BigDecimal("100.00"),
                new BigDecimal("5.00"),
                new BigDecimal("105.00"),
                PaymentMethod.CASH,
                PaymentStatus.PAID,
                List.of()
        );
    }
}
