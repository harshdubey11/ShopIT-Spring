package com.shopit.dto;

import lombok.Data;

@Data
public class PaymentIntentRequest {
    private Double totalAmount;
    private String orderId;
}
