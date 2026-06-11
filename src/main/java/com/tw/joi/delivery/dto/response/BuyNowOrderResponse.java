package com.tw.joi.delivery.dto.response;

import com.tw.joi.delivery.domain.ItemDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BuyNowOrderResponse {

    private String orderId;
    private String customerId;
    private String outletId;
    private List<ItemDetail> itemDetails;
    private BigDecimal totalDiscount;
    private BigDecimal totalAmount;

}
