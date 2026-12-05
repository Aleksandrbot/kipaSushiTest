package com.kipasushi.controller;

import com.kipasushi.dto.CartItemDto;
import com.kipasushi.dto.OrderRequestDto;
import com.kipasushi.model.Order;
import com.kipasushi.service.OrderService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/order/create")
    public String createOrder(@ModelAttribute OrderRequestDto dto, HttpSession session) {
        List<CartItemDto> cart = (List<CartItemDto>) session.getAttribute("cart");
        Order order = orderService.createOrder(dto, cart);
        session.removeAttribute("cart");
        return "redirect:/order/success?id=" + order.getId();
    }

    @GetMapping("/order/success")
    public String orderSuccess(@RequestParam Long id, Model model) {
        model.addAttribute("orderId", id);
        return "order-success";
    }
}