package com.tw.joi.delivery.domain;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public abstract class Product {

    protected String productId;
    protected String productName;
    protected BigDecimal mrp;
    protected String category;
    protected Integer quantity;

    public Product(String productId, String productName, BigDecimal mrp) {
        this.productId = productId;
        this.productName = productName;
        this.mrp = mrp;
    }
}
