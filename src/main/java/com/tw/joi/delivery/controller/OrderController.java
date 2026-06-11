package com.tw.joi.delivery.controller;

import com.tw.joi.delivery.dto.request.AddProductRequest;
import com.tw.joi.delivery.dto.request.BuyNowOrderRequest;
import com.tw.joi.delivery.dto.response.BuyNowOrderResponse;
import com.tw.joi.delivery.dto.response.CartProductInfo;
import com.tw.joi.delivery.service.CartService;
import com.tw.joi.delivery.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/product")
    public ResponseEntity<BuyNowOrderResponse> addProductToCart(@RequestBody BuyNowOrderRequest buyNowOrderRequest) {
        ValidateIncomingRequest(buyNowOrderRequest);
        return ResponseEntity.ok(orderService.addBuyNowForUser(buyNowOrderRequest));
    }

    private void ValidateIncomingRequest(BuyNowOrderRequest buyNowOrderRequest) {
        buyNowOrderRequest.getProducts().forEach()
    }

}
