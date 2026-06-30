package com.sgims.salesservice.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class GSTCalculator {

    public BigDecimal calculateBaseAmount(BigDecimal unitPrice, int quantity) {
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateGstAmount(BigDecimal baseAmount, BigDecimal gstRate) {
        return baseAmount
                .multiply(gstRate)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateLineTotal(BigDecimal unitPrice, int quantity, BigDecimal gstRate) {
        BigDecimal baseAmount = calculateBaseAmount(unitPrice, quantity);
        BigDecimal gstAmount = calculateGstAmount(baseAmount, gstRate);
        return baseAmount.add(gstAmount).setScale(2, RoundingMode.HALF_UP);
    }
}
