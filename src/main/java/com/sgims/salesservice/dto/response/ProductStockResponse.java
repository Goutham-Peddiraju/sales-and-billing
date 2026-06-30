package com.sgims.salesservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductStockResponse {

    private Boolean available;
    private Integer currentStock;
    private String message;
}
