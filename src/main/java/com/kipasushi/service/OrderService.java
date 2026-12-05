package com.kipasushi.service;

import com.kipasushi.dto.CartItemDto;
import com.kipasushi.dto.OrderRequestDto;
import com.kipasushi.model.Order;
import com.kipasushi.util.OrderStatus;
import org.springframework.data.domain.Page;

import java.util.List;

public interface OrderService {

    Order createOrder(OrderRequestDto dto, List<CartItemDto> cart);

    Order findById(Long id);

    Page<Order> findPage(int page, int size, String sortBy, String direction, String status);

    void updateStatus(Long id, OrderStatus status);

    void deleteById(Long id);
}