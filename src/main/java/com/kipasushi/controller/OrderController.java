package com.kipasushi.controller;

import com.kipasushi.dto.CartItemDto;
import com.kipasushi.model.Order;
import com.kipasushi.model.OrderItem;
import com.kipasushi.util.OrderStatus;
import com.kipasushi.repository.OrderItemRepository;
import com.kipasushi.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    @PostMapping("/order/create")
    public String createOrder(@RequestParam String clientName,
                              @RequestParam String clientPhone,
                              @RequestParam String deliveryAddress,
                              @RequestParam String deliveryType,
                              @RequestParam(required = false) String comment,
                              HttpSession session) {

        // Получаем корзину из сессии
        List<CartItemDto> cart = (List<CartItemDto>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            return "redirect:/cart";
        }

        // Вычисляем итоговую сумму
        BigDecimal totalSum = cart.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Создаем заказ
        Order order = new Order();
        order.setClientName(clientName);
        order.setClientPhone(clientPhone);
        order.setDeliveryAddress(deliveryAddress);
        order.setComment(comment);
        order.setTotalSum(totalSum);
        order.setStatus(OrderStatus.НОВЫЙ);
        order.setDeliveryType(deliveryType);
        order.setOrderNumber(generateOrderNumber());

        Order savedOrder = orderRepository.save(order);

        // Сохраняем позиции заказа
        for (CartItemDto item : cart) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setDishName(item.getDishName());
            orderItem.setDishPrice(item.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItemRepository.save(orderItem);
        }

        // Очищаем корзину
        session.removeAttribute("cart");

        return "redirect:/order/success?id=" + savedOrder.getId();
    }

    @GetMapping("/order/success")
    public String orderSuccess(@RequestParam Long id, Model model) {
        model.addAttribute("orderId", id);
        return "order-success";
    }

    private String generateOrderNumber() {
        Order lastOrder = orderRepository.findTopByOrderByIdDesc();
        int lastNumber = 0;

        if (lastOrder != null && lastOrder.getOrderNumber() != null) {
            String lastNumStr = lastOrder.getOrderNumber().substring(1);
            lastNumber = Integer.parseInt(lastNumStr);
        }

        int newNumber = lastNumber + 1;
        char[] letters = {'А', 'Б', 'В', 'Г', 'Д', 'Е', 'Ж'};
        char letter = letters[newNumber % letters.length];

        return letter + String.format("%03d", newNumber);
    }
}