package com.sgims.salesservice.controller;

import com.sgims.salesservice.dto.response.InvoiceResponse;
import com.sgims.salesservice.service.SalesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/invoice")
public class InvoiceController {

    private final SalesService salesService;

    public InvoiceController(SalesService salesService) {
        this.salesService = salesService;
    }

    @GetMapping("/{saleId}")
    public ResponseEntity<InvoiceResponse> getInvoice(@PathVariable Long saleId) {
        return ResponseEntity.ok(salesService.generateInvoice(saleId));
    }
}
