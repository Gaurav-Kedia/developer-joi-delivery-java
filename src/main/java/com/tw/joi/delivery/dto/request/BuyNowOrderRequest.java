package com.tw.joi.delivery.dto.request;

import com.tw.joi.delivery.domain.Product;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BuyNowOrderRequest {

    private String customerId;
    private String outletId;
    private List<Product> Products;

}
