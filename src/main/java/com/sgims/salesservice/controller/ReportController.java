package com.sgims.salesservice.controller;

import com.sgims.salesservice.dto.response.SalesReportResponse;
import com.sgims.salesservice.service.SalesService;
import java.time.LocalDate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reports")
public class ReportController {

    private final SalesService salesService;

    public ReportController(SalesService salesService) {
        this.salesService = salesService;
    }

    @GetMapping("/summary")
    public ResponseEntity<SalesReportResponse> getSummary(
            @RequestParam LocalDate from,
            @RequestParam LocalDate to) {
        return ResponseEntity.ok(salesService.getSalesReport(from, to));
    }

    @GetMapping("/today")
    public ResponseEntity<SalesReportResponse> getTodaySummary() {
        LocalDate today = LocalDate.now();
        return ResponseEntity.ok(salesService.getSalesReport(today, today));
    }
}
