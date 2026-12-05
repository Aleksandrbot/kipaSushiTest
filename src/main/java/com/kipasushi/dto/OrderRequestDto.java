package com.kipasushi.dto;

import lombok.Data;

@Data
public class OrderRequestDto {
    private String clientName;
    private String clientPhone;
    private String deliveryAddress;
    private String deliveryType; // DELIVERY или PICKUP
    private String comment;
}