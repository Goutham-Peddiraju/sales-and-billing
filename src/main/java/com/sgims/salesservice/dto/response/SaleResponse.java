package com.sgims.salesservice.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sgims.salesservice.entity.PaymentMethod;
import com.sgims.salesservice.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaleResponse {

    private Long id;
    private String invoiceNumber;
    private String customerName;
    private String customerPhone;
    private String customerAddress;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate saleDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    private BigDecimal subtotal;
    private BigDecimal gstAmount;
    private BigDecimal totalAmount;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private List<SaleItemResponse> items;
}
