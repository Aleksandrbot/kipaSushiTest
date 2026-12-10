package com.kipasushi.service.impl;

import com.kipasushi.dto.CartItemDto;
import com.kipasushi.dto.OrderRequestDto;
import com.kipasushi.exception.NotFoundException;
import com.kipasushi.model.Order;
import com.kipasushi.model.OrderItem;
import com.kipasushi.repository.OrderItemRepository;
import com.kipasushi.repository.OrderRepository;
import com.kipasushi.service.OrderService;
import com.kipasushi.util.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    @Override
    @Transactional
    public Order createOrder(OrderRequestDto dto, List<CartItemDto> cart) {
        if (cart == null || cart.isEmpty()) {
            throw new IllegalStateException("Корзина пуста");   // ← пока оставляем
        }

        BigDecimal totalSum = cart.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = new Order();
        order.setClientName(dto.getClientName());
        order.setClientPhone(dto.getClientPhone());
        order.setDeliveryAddress(dto.getDeliveryAddress());
        order.setDeliveryType(dto.getDeliveryType());
        order.setComment(dto.getComment());
        order.setTotalSum(totalSum);
        order.setStatus(OrderStatus.НОВЫЙ);

        // СТАЛО:
        Order savedOrder = orderRepository.save(order);   // orderNumber == null
        savedOrder.setOrderNumber(buildOrderNumber(savedOrder.getId()));
        savedOrder = orderRepository.save(savedOrder);


        // Позиции заказа (снэпшот названия и цены)
        for (CartItemDto item : cart) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setDishName(item.getDishName());
            orderItem.setDishPrice(item.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItemRepository.save(orderItem);
        }

        return savedOrder;
    }

    @Override
    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Заказ не найден: " + id));
    }

    @Override
    public Page<Order> findPage(int page, int size, String sortBy, String direction, String status) {
        // Разрешаем сортировку только по createdAt и status
        if (!"createdAt".equals(sortBy) && !"status".equals(sortBy)) {
            sortBy = "createdAt";
        }

        Pageable pageable = PageRequest.of(page, size);
        boolean hasStatus = status != null && !status.isEmpty();

        if (hasStatus) {
            OrderStatus orderStatus = OrderStatus.valueOf(status);
            return orderRepository.findByStatus(orderStatus, pageable);
        }

        if ("status".equals(sortBy)) {
            return direction.equals("asc")
                    ? orderRepository.findAllOrderByStatusAsc(pageable)
                    : orderRepository.findAllOrderByStatusDesc(pageable);
        }

        Sort sort = direction.equals("asc")
                ? Sort.by("createdAt").ascending()
                : Sort.by("createdAt").descending();
        return orderRepository.findAll(PageRequest.of(page, size, sort));
    }

    @Override
    @Transactional
    public void updateStatus(Long id, OrderStatus status) {
        Order order = findById(id);
        order.setStatus(status);
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        orderRepository.deleteById(id);
    }

    private String buildOrderNumber(Long id) {
        char[] letters = {'А', 'Б', 'В', 'Г', 'Д', 'Е', 'Ж'};
        char letter = letters[(int) (id % letters.length)];
        return letter + String.format("%03d", id);
    }
}