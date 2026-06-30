package com.sgims.salesservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sgims.salesservice.dto.request.SaleCreateRequest;
import com.sgims.salesservice.dto.request.SaleItemRequest;
import com.sgims.salesservice.dto.response.SaleResponse;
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
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SalesController.class)
class SalesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SalesService salesService;

    @Test
    void shouldCreateSale() throws Exception {
        when(salesService.createSale(any(SaleCreateRequest.class))).thenReturn(sampleSaleResponse());

        mockMvc.perform(post("/sales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleCreateRequest())))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldGetAllSales() throws Exception {
        when(salesService.getAllSales()).thenReturn(List.of(sampleSaleResponse()));

        mockMvc.perform(get("/sales"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldGetSaleById() throws Exception {
        when(salesService.getSaleById(1L)).thenReturn(sampleSaleResponse());

        mockMvc.perform(get("/sales/1"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldGetSalesByDate() throws Exception {
        when(salesService.getSalesByDate(LocalDate.parse("2026-06-30"))).thenReturn(List.of(sampleSaleResponse()));

        mockMvc.perform(get("/sales/date").param("date", "2026-06-30"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldGetTodaySales() throws Exception {
        when(salesService.getTodaySales()).thenReturn(List.of(sampleSaleResponse()));

        mockMvc.perform(get("/sales/today"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldDeleteSale() throws Exception {
        doNothing().when(salesService).deleteSale(1L);

        mockMvc.perform(delete("/sales/1"))
                .andExpect(status().isNoContent());
    }

    private SaleCreateRequest sampleCreateRequest() {
        return new SaleCreateRequest(
                "Ravi",
                "9999999999",
                "Test Address",
                LocalDate.parse("2026-06-30"),
                PaymentMethod.CASH,
                PaymentStatus.PAID,
                List.of(new SaleItemRequest(10L, "Rice", "BAR-1", 2, new BigDecimal("50.00"), new BigDecimal("5")))
        );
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
