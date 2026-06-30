package com.sgims.salesservice.kafka.event;

import com.sgims.salesservice.entity.PaymentMethod;
import com.sgims.salesservice.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaleCompletedEvent {

    private Long saleId;
    private String invoiceNumber;
    private LocalDate saleDate;
    private BigDecimal totalAmount;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private Integer itemCount;
}
