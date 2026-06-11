package com.tw.joi.delivery.service;

import com.tw.joi.delivery.dto.request.BuyNowOrderRequest;
import com.tw.joi.delivery.dto.response.CartProductInfo;
import com.tw.joi.delivery.seedData.SeedData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.tw.joi.delivery.dto.response.BuyNowOrderResponse;

import java.util.Random;

@Service
@RequiredArgsConstructor
public class OrderService {
    public BuyNowOrderResponse addBuyNowForUser(BuyNowOrderRequest buyNowOrderRequest) {
        String uniqueOrderId = generateUniqueOrderId();
        return null;
    }

    private String generateUniqueOrderId() {
        return String.valueOf(SeedData.getRandomNumberUsingNextInt(10000000, 90000000));
    }

    public static int getRandomNumberUsingNextInt(int min, int max) {
        Random random = new Random();
        return random.nextInt(max - min) + min;
    }
}
