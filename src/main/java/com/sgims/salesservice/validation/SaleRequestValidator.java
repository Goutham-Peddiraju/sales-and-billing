package com.sgims.salesservice.validation;

import com.sgims.salesservice.dto.request.SaleCreateRequest;
import com.sgims.salesservice.dto.request.SaleItemRequest;
import com.sgims.salesservice.exception.InvalidSaleException;
import org.springframework.stereotype.Component;

@Component
public class SaleRequestValidator {

    public void validate(SaleCreateRequest request) {
        if (request == null) {
            throw new InvalidSaleException("Sale request cannot be null");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new InvalidSaleException("At least one sale item is required");
        }

        for (SaleItemRequest item : request.getItems()) {
            if (item.getQuantity() == null || item.getQuantity() < 1) {
                throw new InvalidSaleException("Quantity must be greater than zero");
            }
            if (item.getUnitPrice() == null || item.getUnitPrice().signum() < 0) {
                throw new InvalidSaleException("Unit price must be zero or positive");
            }
        }
    }
}
