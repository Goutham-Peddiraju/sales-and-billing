package com.sgims.salesservice.feign;

import com.sgims.salesservice.dto.request.ReduceStockRequest;
import com.sgims.salesservice.dto.response.ProductStockResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "product-service", url = "${services.product.url:http://localhost:8082}")
public interface ProductFeignClient {

    @GetMapping("/products/check-stock/{id}")
    ProductStockResponse checkStock(@PathVariable("id") Long id);

    @PutMapping("/products/reduce-stock")
    ProductStockResponse reduceStock(@RequestBody ReduceStockRequest request);
}
