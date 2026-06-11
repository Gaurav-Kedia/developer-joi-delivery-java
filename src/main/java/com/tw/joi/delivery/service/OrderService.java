package com.tw.joi.delivery.service;

import com.tw.joi.delivery.domain.ItemDetail;
import com.tw.joi.delivery.domain.Product;
import com.tw.joi.delivery.dto.request.BuyNowOrderRequest;
import com.tw.joi.delivery.dto.response.BuyNowOrderResponse;
import com.tw.joi.delivery.exception.InvalidOrderException;
import com.tw.joi.delivery.seedData.SeedData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final String GROCERY = "grocery";
    private static final String ELECTRONICS = "electronics";
    private static final String HOUSEHOLD = "household";
    private static final BigDecimal ELECTRONICS_MIN_VALUE = BigDecimal.valueOf(500);
    private static final BigDecimal GROCERY_THRESHOLD = BigDecimal.valueOf(1000);
    private static final BigDecimal GROCERY_DISCOUNT_RATE = BigDecimal.valueOf(0.05);
    private static final BigDecimal ELECTRONICS_THRESHOLD = BigDecimal.valueOf(2000);
    private static final BigDecimal ELECTRONICS_DISCOUNT_RATE = BigDecimal.valueOf(0.10);

    public BuyNowOrderResponse createOrder(BuyNowOrderRequest request) {
        validateRequest(request);
        
        Map<String, List<Product>> productsByCategory = groupProductsByCategory(request.getProducts());
        Map<String, CategoryCalculation> categoryCalculations = new HashMap<>();
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        List<ItemDetail> itemDetails = new ArrayList<>();
        
        for (Map.Entry<String, List<Product>> entry : productsByCategory.entrySet()) {
            String category = entry.getKey();
            List<Product> products = entry.getValue();
            
            CategoryCalculation calculation = calculateCategoryTotal(category, products);
            categoryCalculations.put(category, calculation);
            
            totalAmount = totalAmount.add(calculation.getNetAmount());
            totalDiscount = totalDiscount.add(calculation.getDiscount());
            itemDetails.addAll(calculation.getItemDetails());
        }
        
        return BuyNowOrderResponse.builder()
            .orderId(generateUniqueOrderId())
            .customerId(request.getCustomerId())
            .outletId(request.getOutletId())
            .itemDetails(itemDetails)
            .totalDiscount(totalDiscount)
            .totalAmount(totalAmount)
            .build();
    }

    private void validateRequest(BuyNowOrderRequest request) {
        if (request == null) {
            throw new InvalidOrderException("Request cannot be null");
        }
        
        if (request.getCustomerId() == null || request.getCustomerId().trim().isEmpty()) {
            throw new InvalidOrderException("CustomerId cannot be empty");
        }
        
        if (request.getOutletId() == null || request.getOutletId().trim().isEmpty()) {
            throw new InvalidOrderException("OutletId cannot be empty");
        }
        
        if (request.getProducts() == null || request.getProducts().isEmpty()) {
            throw new InvalidOrderException("Products list cannot be empty");
        }
        
        for (Product product : request.getProducts()) {
            validateProduct(product);
        }
    }

    private void validateProduct(Product product) {
        if (product == null) {
            throw new InvalidOrderException("Product cannot be null");
        }
        
        if (product.getProductId() == null || product.getProductId().trim().isEmpty()) {
            throw new InvalidOrderException("ProductId cannot be empty");
        }
        
        if (product.getCategory() == null || product.getCategory().trim().isEmpty()) {
            throw new InvalidOrderException("Category cannot be empty");
        }
        
        String category = product.getCategory().toLowerCase();
        if (!category.equals(GROCERY) && !category.equals(ELECTRONICS) && !category.equals(HOUSEHOLD)) {
            throw new InvalidOrderException(
                "Invalid category: " + product.getCategory() + ". Supported: grocery, electronics, household"
            );
        }
        
        if (product.getQuantity() == null || product.getQuantity() <= 0) {
            throw new InvalidOrderException("Quantity must be greater than 0 for product: " + product.getProductId());
        }
        
        if (product.getMrp() == null || product.getMrp().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidOrderException("Price must be greater than 0 for product: " + product.getProductId());
        }
        
        // Validate electronics minimum order value
        if (category.equals(ELECTRONICS)) {
            BigDecimal lineTotal = product.getMrp().multiply(BigDecimal.valueOf(product.getQuantity()));
            if (lineTotal.compareTo(ELECTRONICS_MIN_VALUE) < 0) {
                throw new InvalidOrderException(
                    "Electronics order value must be at least " + ELECTRONICS_MIN_VALUE + 
                    ". Current order value: " + lineTotal
                );
            }
        }
    }

    private Map<String, List<Product>> groupProductsByCategory(List<Product> products) {
        return products.stream()
            .collect(Collectors.groupingBy(p -> p.getCategory().toLowerCase()));
    }

    private CategoryCalculation calculateCategoryTotal(String category, List<Product> products) {
        BigDecimal categoryTotal = BigDecimal.ZERO;
        List<ItemDetail> itemDetails = new ArrayList<>();
        
        for (Product product : products) {
            BigDecimal lineTotal = product.getMrp().multiply(BigDecimal.valueOf(product.getQuantity()));
            categoryTotal = categoryTotal.add(lineTotal);
            
            ItemDetail detail = new ItemDetail(
                category,
                product.getQuantity(),
                product.getMrp()
            );
            itemDetails.add(detail);
        }
        
        BigDecimal discount = calculateDiscount(category, categoryTotal);
        BigDecimal netAmount = categoryTotal.subtract(discount);
        
        return new CategoryCalculation(categoryTotal, discount, netAmount, itemDetails);
    }

    private BigDecimal calculateDiscount(String category, BigDecimal categoryTotal) {
        if (GROCERY.equals(category) && categoryTotal.compareTo(GROCERY_THRESHOLD) > 0) {
            return categoryTotal.multiply(GROCERY_DISCOUNT_RATE);
        }
        
        if (ELECTRONICS.equals(category) && categoryTotal.compareTo(ELECTRONICS_THRESHOLD) > 0) {
            return categoryTotal.multiply(ELECTRONICS_DISCOUNT_RATE);
        }
        
        return BigDecimal.ZERO;
    }

    private String generateUniqueOrderId() {
        return "ORD-" + System.currentTimeMillis() + "-" + getRandomNumber(1000, 9999);
    }

    private int getRandomNumber(int min, int max) {
        Random random = new Random();
        return random.nextInt((max - min) + 1) + min;
    }

    private static class CategoryCalculation {
        private final BigDecimal categoryTotal;
        private final BigDecimal discount;
        private final BigDecimal netAmount;
        private final List<ItemDetail> itemDetails;

        CategoryCalculation(BigDecimal categoryTotal, BigDecimal discount, BigDecimal netAmount, List<ItemDetail> itemDetails) {
            this.categoryTotal = categoryTotal;
            this.discount = discount;
            this.netAmount = netAmount;
            this.itemDetails = itemDetails;
        }

        public BigDecimal getDiscount() {
            return discount;
        }

        public BigDecimal getNetAmount() {
            return netAmount;
        }

        public List<ItemDetail> getItemDetails() {
            return itemDetails;
        }
    }
}
