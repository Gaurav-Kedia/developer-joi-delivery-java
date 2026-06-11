package com.tw.joi.delivery.controller;

import com.tw.joi.delivery.dto.request.BuyNowOrderRequest;
import com.tw.joi.delivery.dto.response.BuyNowOrderResponse;
import com.tw.joi.delivery.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

    @PostMapping("/create")
    public ResponseEntity<BuyNowOrderResponse> createOrder(@RequestBody BuyNowOrderRequest buyNowOrderRequest) {
        BuyNowOrderResponse response = orderService.createOrder(buyNowOrderRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
