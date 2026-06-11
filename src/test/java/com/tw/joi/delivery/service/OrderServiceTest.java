package com.tw.joi.delivery.service;

import com.tw.joi.delivery.domain.Product;
import com.tw.joi.delivery.dto.request.BuyNowOrderRequest;
import com.tw.joi.delivery.dto.response.BuyNowOrderResponse;
import com.tw.joi.delivery.exception.InvalidOrderException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OrderService Tests")
class OrderServiceTest {

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService();
    }

    @Nested
    @DisplayName("Order Creation - Happy Path")
    class OrderCreation {

        @Test
        @DisplayName("Should create order with grocery items below discount threshold")
        void shouldCreateOrderWithGroceryBelowThreshold() {
            BuyNowOrderRequest request = createGroceryOrderRequest(800);
            BuyNowOrderResponse response = orderService.createOrder(request);

            assertNotNull(response);
            assertNotNull(response.getOrderId());
            assertEquals("user101", response.getCustomerId());
            assertEquals("store101", response.getOutletId());
            assertEquals(BigDecimal.ZERO, response.getTotalDiscount());
            assertEquals(800, response.getTotalAmount().intValue());
        }

        @Test
        @DisplayName("Should create order with grocery items above discount threshold and apply 5% discount")
        void shouldCreateOrderWithGroceryAboveThreshold() {
            BuyNowOrderRequest request = createGroceryOrderRequest(1500);
            BuyNowOrderResponse response = orderService.createOrder(request);

            assertNotNull(response);
            assertEquals("user101", response.getCustomerId());
            assertEquals(75, response.getTotalDiscount().intValue()); // 5% of 1500
            assertEquals(1425, response.getTotalAmount().intValue()); // 1500 - 75
        }

        @Test
        @DisplayName("Should create order with electronics below discount threshold")
        void shouldCreateOrderWithElectronicsBelowThreshold() {
            BuyNowOrderRequest request = createElectronicsOrderRequest(1500);
            BuyNowOrderResponse response = orderService.createOrder(request);

            assertNotNull(response);
            assertEquals(BigDecimal.ZERO, response.getTotalDiscount());
            assertEquals(1500, response.getTotalAmount().intValue());
        }

        @Test
        @DisplayName("Should create order with electronics above discount threshold and apply 10% discount")
        void shouldCreateOrderWithElectronicsAboveThreshold() {
            BuyNowOrderRequest request = createElectronicsOrderRequest(2500);
            BuyNowOrderResponse response = orderService.createOrder(request);

            assertNotNull(response);
            assertEquals(250, response.getTotalDiscount().intValue()); // 10% of 2500
            assertEquals(2250, response.getTotalAmount().intValue()); // 2500 - 250
        }

        @Test
        @DisplayName("Should create order with household items (no discount)")
        void shouldCreateOrderWithHousehold() {
            BuyNowOrderRequest request = createHouseholdOrderRequest(3000);
            BuyNowOrderResponse response = orderService.createOrder(request);

            assertNotNull(response);
            assertEquals(BigDecimal.ZERO, response.getTotalDiscount());
            assertEquals(3000, response.getTotalAmount().intValue());
        }

        @Test
        @DisplayName("Should create order with mixed categories")
        void shouldCreateOrderWithMixedCategories() {
            BuyNowOrderRequest request = new BuyNowOrderRequest();
            request.setCustomerId("user101");
            request.setOutletId("store101");
            
            List<Product> products = new ArrayList<>();
            products.add(createProduct("prod1", "Groceries", "grocery", 1200, 1)); // 5% discount = 60
            products.add(createProduct("prod2", "Laptop", "electronics", 2500, 1)); // 10% discount = 250
            products.add(createProduct("prod3", "Pillow", "household", 500, 1)); // no discount
            
            request.setProducts(products);

            BuyNowOrderResponse response = orderService.createOrder(request);

            assertNotNull(response);
            assertEquals(3, response.getItemDetails().size());
            assertEquals(310, response.getTotalDiscount().intValue()); // 60 + 250
            assertEquals(3890, response.getTotalAmount().intValue()); // 1200 + 2500 + 500 - 310
        }
    }

    @Nested
    @DisplayName("Validation Rules - Negative Cases")
    class ValidationRules {

        @Test
        @DisplayName("Should reject order with null customerId")
        void shouldRejectNullCustomerId() {
            BuyNowOrderRequest request = createGroceryOrderRequest(1000);
            request.setCustomerId(null);

            assertThrows(InvalidOrderException.class, () -> orderService.createOrder(request),
                "Expected exception for null customerId");
        }

        @Test
        @DisplayName("Should reject order with empty customerId")
        void shouldRejectEmptyCustomerId() {
            BuyNowOrderRequest request = createGroceryOrderRequest(1000);
            request.setCustomerId("   ");

            assertThrows(InvalidOrderException.class, () -> orderService.createOrder(request),
                "Expected exception for empty customerId");
        }

        @Test
        @DisplayName("Should reject order with null outletId")
        void shouldRejectNullOutletId() {
            BuyNowOrderRequest request = createGroceryOrderRequest(1000);
            request.setOutletId(null);

            assertThrows(InvalidOrderException.class, () -> orderService.createOrder(request),
                "Expected exception for null outletId");
        }

        @Test
        @DisplayName("Should reject order with empty products")
        void shouldRejectEmptyProducts() {
            BuyNowOrderRequest request = new BuyNowOrderRequest();
            request.setCustomerId("user101");
            request.setOutletId("store101");
            request.setProducts(new ArrayList<>());

            assertThrows(InvalidOrderException.class, () -> orderService.createOrder(request),
                "Expected exception for empty products");
        }

        @Test
        @DisplayName("Should reject order with null products")
        void shouldRejectNullProducts() {
            BuyNowOrderRequest request = new BuyNowOrderRequest();
            request.setCustomerId("user101");
            request.setOutletId("store101");
            request.setProducts(null);

            assertThrows(InvalidOrderException.class, () -> orderService.createOrder(request),
                "Expected exception for null products");
        }

        @Test
        @DisplayName("Should reject order with invalid category")
        void shouldRejectInvalidCategory() {
            BuyNowOrderRequest request = new BuyNowOrderRequest();
            request.setCustomerId("user101");
            request.setOutletId("store101");
            
            List<Product> products = new ArrayList<>();
            products.add(createProduct("prod1", "Invalid", "cosmetics", 100, 1));
            request.setProducts(products);

            assertThrows(InvalidOrderException.class, () -> orderService.createOrder(request),
                "Expected exception for invalid category");
        }

        @Test
        @DisplayName("Should reject electronics order below minimum value (500)")
        void shouldRejectElectronicsBelowMinValue() {
            BuyNowOrderRequest request = new BuyNowOrderRequest();
            request.setCustomerId("user101");
            request.setOutletId("store101");
            
            List<Product> products = new ArrayList<>();
            products.add(createProduct("prod1", "Cable", "electronics", 300, 1)); // Total = 300 < 500
            request.setProducts(products);

            InvalidOrderException exception = assertThrows(InvalidOrderException.class, 
                () -> orderService.createOrder(request));
            assertTrue(exception.getMessage().contains("must be at least"));
        }

        @Test
        @DisplayName("Should reject order with zero quantity")
        void shouldRejectZeroQuantity() {
            BuyNowOrderRequest request = new BuyNowOrderRequest();
            request.setCustomerId("user101");
            request.setOutletId("store101");
            
            List<Product> products = new ArrayList<>();
            products.add(createProduct("prod1", "Bread", "grocery", 100, 0));
            request.setProducts(products);

            assertThrows(InvalidOrderException.class, () -> orderService.createOrder(request),
                "Expected exception for zero quantity");
        }

        @Test
        @DisplayName("Should reject order with zero price")
        void shouldRejectZeroPrice() {
            BuyNowOrderRequest request = new BuyNowOrderRequest();
            request.setCustomerId("user101");
            request.setOutletId("store101");
            
            List<Product> products = new ArrayList<>();
            products.add(createProduct("prod1", "Bread", "grocery", 0, 1));
            request.setProducts(products);

            assertThrows(InvalidOrderException.class, () -> orderService.createOrder(request),
                "Expected exception for zero price");
        }
    }

    @Nested
    @DisplayName("Discount Calculation")
    class DiscountCalculation {

        @Test
        @DisplayName("Grocery: exactly 1000 should not get discount")
        void groceryExactly1000NoDiscount() {
            BuyNowOrderRequest request = createGroceryOrderRequest(1000);
            BuyNowOrderResponse response = orderService.createOrder(request);

            assertEquals(BigDecimal.ZERO, response.getTotalDiscount());
        }

        @Test
        @DisplayName("Grocery: 1001 should get 5% discount")
        void groceryAbove1000Gets5Percent() {
            BuyNowOrderRequest request = createGroceryOrderRequest(1001);
            BuyNowOrderResponse response = orderService.createOrder(request);

            BigDecimal expectedDiscount = new BigDecimal("50.05"); // 5% of 1001
            assertEquals(expectedDiscount.setScale(2, java.math.RoundingMode.HALF_UP), 
                        response.getTotalDiscount().setScale(2, java.math.RoundingMode.HALF_UP));
        }

        @Test
        @DisplayName("Electronics: exactly 2000 should not get discount")
        void electronicsExactly2000NoDiscount() {
            BuyNowOrderRequest request = createElectronicsOrderRequest(2000);
            BuyNowOrderResponse response = orderService.createOrder(request);

            assertEquals(BigDecimal.ZERO, response.getTotalDiscount());
        }

        @Test
        @DisplayName("Electronics: 2001 should get 10% discount")
        void electronicsAbove2000Gets10Percent() {
            BuyNowOrderRequest request = createElectronicsOrderRequest(2001);
            BuyNowOrderResponse response = orderService.createOrder(request);

            BigDecimal expectedDiscount = new BigDecimal("200.10"); // 10% of 2001
            assertEquals(expectedDiscount.setScale(2, java.math.RoundingMode.HALF_UP), 
                        response.getTotalDiscount().setScale(2, java.math.RoundingMode.HALF_UP));
        }
    }

    // Helper methods
    private BuyNowOrderRequest createGroceryOrderRequest(int amount) {
        BuyNowOrderRequest request = new BuyNowOrderRequest();
        request.setCustomerId("user101");
        request.setOutletId("store101");
        
        List<Product> products = new ArrayList<>();
        products.add(createProduct("prod1", "Vegetables", "grocery", amount, 1));
        request.setProducts(products);
        
        return request;
    }

    private BuyNowOrderRequest createElectronicsOrderRequest(int amount) {
        BuyNowOrderRequest request = new BuyNowOrderRequest();
        request.setCustomerId("user101");
        request.setOutletId("store101");
        
        List<Product> products = new ArrayList<>();
        products.add(createProduct("prod1", "Phone", "electronics", amount, 1));
        request.setProducts(products);
        
        return request;
    }

    private BuyNowOrderRequest createHouseholdOrderRequest(int amount) {
        BuyNowOrderRequest request = new BuyNowOrderRequest();
        request.setCustomerId("user101");
        request.setOutletId("store101");
        
        List<Product> products = new ArrayList<>();
        products.add(createProduct("prod1", "Bedsheet", "household", amount, 1));
        request.setProducts(products);
        
        return request;
    }

    private Product createProduct(String id, String name, String category, int price, int quantity) {
        Product product = new Product(id, name, BigDecimal.valueOf(price)) {
        };
        product.setCategory(category);
        product.setQuantity(quantity);
        return product;
    }
}
