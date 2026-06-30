package com.sgims.salesservice.dto.request;

import com.sgims.salesservice.entity.PaymentMethod;
import com.sgims.salesservice.entity.PaymentStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaleCreateRequest {

    @NotBlank
    private String customerName;

    private String customerPhone;

    private String customerAddress;

    private LocalDate saleDate = LocalDate.now();

    @NotNull
    private PaymentMethod paymentMethod = PaymentMethod.CASH;

    @NotNull
    private PaymentStatus paymentStatus = PaymentStatus.PAID;

    @Valid
    @NotEmpty
    private List<SaleItemRequest> items = new ArrayList<>();
}
