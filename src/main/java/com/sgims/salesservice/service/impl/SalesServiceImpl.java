package com.sgims.salesservice.service.impl;

import com.sgims.salesservice.dto.request.ReduceStockRequest;
import com.sgims.salesservice.dto.request.SaleCreateRequest;
import com.sgims.salesservice.dto.request.SaleItemRequest;
import com.sgims.salesservice.dto.response.InvoiceResponse;
import com.sgims.salesservice.dto.response.ProductStockResponse;
import com.sgims.salesservice.dto.response.SaleResponse;
import com.sgims.salesservice.dto.response.SalesReportResponse;
import com.sgims.salesservice.entity.Sale;
import com.sgims.salesservice.entity.SaleItem;
import com.sgims.salesservice.exception.InvalidSaleException;
import com.sgims.salesservice.exception.ResourceNotFoundException;
import com.sgims.salesservice.feign.ProductFeignClient;
import com.sgims.salesservice.kafka.event.SaleCompletedEvent;
import com.sgims.salesservice.kafka.producer.SalesProducer;
import com.sgims.salesservice.mapper.SaleMapper;
import com.sgims.salesservice.repository.SaleRepository;
import com.sgims.salesservice.service.SalesService;
import com.sgims.salesservice.util.GSTCalculator;
import com.sgims.salesservice.util.InvoiceGenerator;
import com.sgims.salesservice.validation.SaleRequestValidator;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SalesServiceImpl implements SalesService {

    private static final BigDecimal DEFAULT_GST_RATE = BigDecimal.valueOf(18);

    private final SaleRepository saleRepository;
    private final ProductFeignClient productFeignClient;
    private final SalesProducer salesProducer;
    private final SaleMapper saleMapper;
    private final GSTCalculator gstCalculator;
    private final InvoiceGenerator invoiceGenerator;
    private final SaleRequestValidator saleRequestValidator;

    public SalesServiceImpl(SaleRepository saleRepository,
                            ProductFeignClient productFeignClient,
                            SalesProducer salesProducer,
                            SaleMapper saleMapper,
                            GSTCalculator gstCalculator,
                            InvoiceGenerator invoiceGenerator,
                            SaleRequestValidator saleRequestValidator) {
        this.saleRepository = saleRepository;
        this.productFeignClient = productFeignClient;
        this.salesProducer = salesProducer;
        this.saleMapper = saleMapper;
        this.gstCalculator = gstCalculator;
        this.invoiceGenerator = invoiceGenerator;
        this.saleRequestValidator = saleRequestValidator;
    }

    @Override
    public SaleResponse createSale(SaleCreateRequest request) {
        saleRequestValidator.validate(request);

        Sale sale = saleMapper.toEntity(request);
        sale.setCreatedAt(LocalDateTime.now());

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal gstAmount = BigDecimal.ZERO;

        for (SaleItemRequest itemRequest : request.getItems()) {
            ProductStockResponse stockResponse = productFeignClient.checkStock(itemRequest.getProductId());
            if (stockResponse == null || Boolean.FALSE.equals(stockResponse.getAvailable())) {
                throw new InvalidSaleException("Product " + itemRequest.getProductId() + " is not available in stock");
            }
            if (stockResponse.getCurrentStock() != null && stockResponse.getCurrentStock() < itemRequest.getQuantity()) {
                throw new InvalidSaleException("Insufficient stock for product " + itemRequest.getProductId());
            }

            productFeignClient.reduceStock(new ReduceStockRequest(itemRequest.getProductId(), itemRequest.getQuantity()));

            SaleItem item = saleMapper.toEntity(itemRequest);
            BigDecimal lineBaseAmount = gstCalculator.calculateBaseAmount(itemRequest.getUnitPrice(), itemRequest.getQuantity());
            BigDecimal rate = itemRequest.getGstRate() != null ? itemRequest.getGstRate() : DEFAULT_GST_RATE;
            BigDecimal itemGst = gstCalculator.calculateGstAmount(lineBaseAmount, rate);
            BigDecimal lineTotal = gstCalculator.calculateLineTotal(itemRequest.getUnitPrice(), itemRequest.getQuantity(), rate);

            item.setGstRate(rate);
            item.setGstAmount(itemGst);
            item.setLineTotal(lineTotal);
            sale.addItem(item);

            subtotal = subtotal.add(lineBaseAmount);
            gstAmount = gstAmount.add(itemGst);
        }

        sale.setSubtotal(subtotal);
        sale.setGstAmount(gstAmount);
        sale.setTotalAmount(subtotal.add(gstAmount));

        Sale savedSale = saleRepository.save(sale);
        savedSale.setInvoiceNumber(invoiceGenerator.createInvoiceNumber(savedSale.getSaleDate(), savedSale.getId()));
        savedSale = saleRepository.save(savedSale);

        salesProducer.publishSaleCompleted(new SaleCompletedEvent(
                savedSale.getId(),
                savedSale.getInvoiceNumber(),
                savedSale.getSaleDate(),
                savedSale.getTotalAmount(),
                savedSale.getPaymentMethod(),
                savedSale.getPaymentStatus(),
                savedSale.getItems().size()
        ));

        return saleMapper.toResponse(savedSale);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SaleResponse> getAllSales() {
        return saleRepository.findAll().stream()
                .map(saleMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SaleResponse getSaleById(Long id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id " + id));
        return saleMapper.toResponse(sale);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SaleResponse> getSalesByDate(LocalDate date) {
        return saleRepository.findBySaleDate(date).stream()
                .map(saleMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SaleResponse> getTodaySales() {
        return getSalesByDate(LocalDate.now());
    }

    @Override
    public void deleteSale(Long id) {
        if (!saleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Sale not found with id " + id);
        }
        saleRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse generateInvoice(Long saleId) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id " + saleId));
        SaleResponse response = saleMapper.toResponse(sale);
        String invoiceText = invoiceGenerator.generateInvoiceText(response);
        return saleMapper.toInvoiceResponse(sale, invoiceText);
    }

    @Override
    @Transactional(readOnly = true)
    public SalesReportResponse getSalesReport(LocalDate from, LocalDate to) {
        List<Sale> sales = saleRepository.findBySaleDateBetween(from, to);

        BigDecimal grossSales = sales.stream()
                .map(Sale::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal gstCollected = sales.stream()
                .map(Sale::getGstAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return saleMapper.toReportResponse(from, to, sales.size(), grossSales, gstCollected);
    }
}
