package com.sgims.salesservice.util;

import com.sgims.salesservice.dto.response.SaleItemResponse;
import com.sgims.salesservice.dto.response.SaleResponse;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.StringJoiner;
import org.springframework.stereotype.Component;

@Component
public class InvoiceGenerator {

    public String createInvoiceNumber(LocalDate saleDate, Long saleId) {
        String datePart = saleDate.format(DateTimeFormatter.BASIC_ISO_DATE);
        return "INV-" + datePart + "-" + String.format("%06d", saleId);
    }

    public String generateInvoiceText(SaleResponse sale) {
        StringBuilder builder = new StringBuilder();
        builder.append("Invoice Number: ").append(sale.getInvoiceNumber()).append('\n');
        builder.append("Customer: ").append(sale.getCustomerName()).append('\n');
        builder.append("Sale Date: ").append(sale.getSaleDate()).append('\n');
        builder.append("Payment Method: ").append(sale.getPaymentMethod()).append('\n');
        builder.append("Payment Status: ").append(sale.getPaymentStatus()).append("\n\n");
        builder.append("Items:\n");

        for (SaleItemResponse item : sale.getItems()) {
            builder.append("- ")
                    .append(item.getProductName() != null ? item.getProductName() : "Product ")
                    .append(item.getProductId())
                    .append(" x ")
                    .append(item.getQuantity())
                    .append(" = ")
                    .append(item.getLineTotal())
                    .append('\n');
        }

        builder.append('\n');
        builder.append("Subtotal: ").append(sale.getSubtotal()).append('\n');
        builder.append("GST: ").append(sale.getGstAmount()).append('\n');
        builder.append("Total: ").append(sale.getTotalAmount()).append('\n');
        return builder.toString();
    }
}
