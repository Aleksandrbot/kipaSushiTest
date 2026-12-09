package com.kipasushi.controller;

import com.kipasushi.dto.CartItemDto;
import com.kipasushi.dto.OrderRequestDto;
import com.kipasushi.model.Dish;
import com.kipasushi.repository.DishRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

//управление корзиной (с хранением в сессии)

@Controller
@RequiredArgsConstructor
public class CartController {

    private final DishRepository dishRepository;

    // Добавление товара в корзину
    @PostMapping("/cart/add/{dishId}")
    @ResponseBody
    public String addToCartAjax(@PathVariable Long dishId,
                                @RequestParam(defaultValue = "1") Integer quantity,
                                HttpSession session) {
        List<CartItemDto> cart = getCartFromSession(session);

        Optional<CartItemDto> existingItem = cart.stream()
                .filter(item -> item.getDishId().equals(dishId))
                .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(existingItem.get().getQuantity() + quantity);
        } else {
            Dish dish = dishRepository.findById(dishId).orElseThrow();
            CartItemDto newItem = new CartItemDto();
            newItem.setDishId(dish.getId());
            newItem.setDishName(dish.getName());
            newItem.setPrice(dish.getPrice());
            newItem.setQuantity(quantity);
            cart.add(newItem);
        }

        session.setAttribute("cart", cart);
        return "OK";
    }

    // Просмотр корзины
    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        List<CartItemDto> cart = getCartFromSession(session);
        BigDecimal total = cart.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("cartItems", cart);
        model.addAttribute("total", total);

        // ⬇⬇⬇ ВОТ ЭТА ПРАВКА ⬇⬇⬇
        if (!model.containsAttribute("orderRequestDto")) {
            model.addAttribute("orderRequestDto", new OrderRequestDto());
        }

        return "cart";
    }

    // Обновление количества
    @PostMapping("/cart/update/{dishId}")
    public String updateQuantity(@PathVariable Long dishId,
                                 @RequestParam Integer quantity,
                                 HttpSession session) {
        List<CartItemDto> cart = getCartFromSession(session);
        cart.stream()
                .filter(item -> item.getDishId().equals(dishId))
                .findFirst()
                .ifPresent(item -> item.setQuantity(quantity));

        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    // Удаление из корзины
    @GetMapping("/cart/remove/{dishId}")
    public String removeFromCart(@PathVariable Long dishId, HttpSession session) {
        List<CartItemDto> cart = getCartFromSession(session);
        cart.removeIf(item -> item.getDishId().equals(dishId));
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    // Очистка корзины
    @GetMapping("/cart/clear")
    public String clearCart(HttpSession session) {
        session.removeAttribute("cart");
        return "redirect:/cart";
    }

    // Вспомогательный метод - получение корзины из сессии
    private List<CartItemDto> getCartFromSession(HttpSession session) {
        List<CartItemDto> cart = (List<CartItemDto>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
        }
        return cart;
    }

    //новый метод для получения количества
    @GetMapping("/cart/count")
    @ResponseBody
    public Map<String, Integer> getCartCount(HttpSession session) {
        List<CartItemDto> cart = getCartFromSession(session);
        int count = cart.stream().mapToInt(CartItemDto::getQuantity).sum();
        return Map.of("count", count);
    }

}