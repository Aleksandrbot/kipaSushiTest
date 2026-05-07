package com.kipasushi.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CartItemDto {
    private Long dishId;
    private String dishName;
    private BigDecimal price;
    private Integer quantity;
}