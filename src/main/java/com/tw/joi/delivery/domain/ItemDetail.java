package com.tw.joi.delivery.domain;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemDetail {

    private String category;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal lineTotal;
    private BigDecimal categoryDiscount;

    public ItemDetail(String category, Integer quantity, BigDecimal price) {
        this.category = category;
        this.quantity = quantity;
        this.price = price;
        this.lineTotal = price.multiply(BigDecimal.valueOf(quantity));
        this.categoryDiscount = BigDecimal.ZERO;
    }
}
