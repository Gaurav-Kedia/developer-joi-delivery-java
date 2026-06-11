package com.tw.joi.delivery.seedData;

import com.tw.joi.delivery.domain.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class SeedData {

    public static GroceryStore store101 = SeedData.createGroceryStore("Fresh Picks", "store101");
    public static GroceryStore store102 = SeedData.createGroceryStore("Natural Choice", "store102");
    public static ElectronicStore electronicStore103 = SeedData.createElectronicStore("Electronics Hub", "store103");
    public static HouseHoldStore houseHoldStore104 = SeedData.createHouseHoldStore("Home Essentials", "store104");

    public static User user101= SeedData.createUser("user101", "John", "Doe");

    public static Map<String, Cart> cartForUsers = Map.of(
        "user101", createCartForUser("user101", "John", "Doe", "cart101"),
        "user102", createCartForUser("user102", "Rachel", "Zane", "cart102"));

    public static List<GroceryProduct> groceryProducts =
        Arrays.asList(createGroceryProduct("Wheat Bread", "product101", store101),
                      createGroceryProduct("Spinach", "product102", store101),
                      createGroceryProduct("Crackers", "product103", store101));


    public static List<ElectronicProduct> ElectronicProducts =
            Arrays.asList(createElectronicProduct("TV", "product104", electronicStore103),
                    createElectronicProduct("Washing machine", "product105", electronicStore103),
                    createElectronicProduct("Iron", "product106", electronicStore103));


    public static List<HouseHoldProduct> HouseHoldProducts =
            Arrays.asList(createHouseHoldProduct("Sofa", "product107", houseHoldStore104),
                    createHouseHoldProduct("Bed", "product108", houseHoldStore104),
                    createHouseHoldProduct("Door", "product109", houseHoldStore104));


    public static List<User> users = Arrays.asList(user101);

    public static Cart createCartForUser(String userId, String firstName, String lastName,
                                         String cartId) {
        return Cart.builder()
            .cartId(cartId)
            .outlet(store101)
            .user(user101)
            .build();
    }

    public static GroceryStore createGroceryStore(String outletName, String storeId) {
        return GroceryStore.builder()
            .name(outletName)
            .outletId(storeId)
            .build();
    }

    public static ElectronicStore createElectronicStore(String outletName, String storeId) {
        return ElectronicStore.builder()
                .name(outletName)
                .outletId(storeId)
                .build();
    }

    public static HouseHoldStore createHouseHoldStore(String outletName, String storeId) {
        return HouseHoldStore.builder()
                .name(outletName)
                .outletId(storeId)
                .build();
    }



    public static User createUser(String userId, String firstName, String lastName) {
        return User.builder()
            .userId(userId)
            .firstName(firstName)
            .lastName(lastName)
            .email(firstName + "." + lastName + "@gmail.com")
            .phoneNumber(String.valueOf(SeedData.getRandomNumberUsingNextInt(100000000, 900000000)))
            .build();
    }

    public static int getRandomNumberUsingNextInt(int min, int max) {
        Random random = new Random();
        return random.nextInt(max - min) + min;
    }

    private static GroceryProduct createGroceryProduct(String productName,
                                                       String productId, GroceryStore store) {
        return GroceryProduct.builder()
            .productName(productName)
            .productId(productId)
            .mrp(BigDecimal.valueOf(10.5))
            .weight(BigDecimal.valueOf(500.00))
            .store(store)
            .threshold(10)
            .availableStock(30)
            .build();
    }

    private static ElectronicProduct createElectronicProduct(String productName,
                                                       String productId, ElectronicStore store) {
        return ElectronicProduct.builder()
                .productName(productName)
                .productId(productId)
                .mrp(BigDecimal.valueOf(10.5))
                .weight(BigDecimal.valueOf(500.00))
                .store(store)
                .threshold(10)
                .availableStock(30)
                .build();
    }

    private static HouseHoldProduct createHouseHoldProduct(String productName,
                                                       String productId, HouseHoldStore store) {
        return HouseHoldProduct.builder()
                .productName(productName)
                .productId(productId)
                .mrp(BigDecimal.valueOf(10.5))
                .weight(BigDecimal.valueOf(500.00))
                .store(store)
                .threshold(10)
                .availableStock(30)
                .build();
    }

}
