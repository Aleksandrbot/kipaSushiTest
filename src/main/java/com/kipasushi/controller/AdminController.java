package com.kipasushi.controller;

import com.kipasushi.model.Category;
import com.kipasushi.model.Dish;
import com.kipasushi.model.Order;
import com.kipasushi.service.CategoryService;
import com.kipasushi.service.DishService;
import com.kipasushi.service.OrderService;
import com.kipasushi.util.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final OrderService orderService;
    private final DishService dishService;
    private final CategoryService categoryService;

    @GetMapping("/login")
    public String login() {
        return "admin/login";
    }

    // ===== Управление заказами =====

    @GetMapping("/orders")
    public String orders(Model model,
                         @RequestParam(defaultValue = "createdAt") String sortBy,
                         @RequestParam(defaultValue = "desc") String direction,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "20") int size,
                         @RequestParam(required = false) String status) {

        Page<Order> orderPage = orderService.findPage(page, size, sortBy, direction, status);

        model.addAttribute("orders", orderPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", orderPage.getTotalPages());
        model.addAttribute("totalItems", orderPage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("currentStatus", status != null ? status : "");

        return "admin/orders";
    }

    @PostMapping("/order/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        orderService.updateStatus(id, status);
        return "redirect:/admin/orders";
    }

    @GetMapping("/order/{id}")
    public String orderDetails(@PathVariable Long id, Model model) {
        Order order = orderService.findById(id);
        model.addAttribute("order", order);
        return "admin/order-details";
    }

    @GetMapping("/order/delete/{id}")
    public String deleteOrder(@PathVariable Long id) {
        orderService.deleteById(id);
        return "redirect:/admin/orders";
    }

    // ===== Управление блюдами =====

    @GetMapping("/dishes")
    public String dishes(Model model) {
        model.addAttribute("dishes", dishService.findAll());
        return "admin/dishes";
    }

    @GetMapping("/dish/create")
    public String createDishForm(Model model) {
        model.addAttribute("dish", new Dish());
        model.addAttribute("categories", categoryService.findAll());
        return "admin/dish-form";
    }

    @GetMapping("/dish/edit/{id}")
    public String editDishForm(@PathVariable Long id, Model model) {
        model.addAttribute("dish", dishService.findById(id));
        model.addAttribute("categories", categoryService.findAll());
        return "admin/dish-form";
    }

    @PostMapping("/dish/save")
    public String saveDish(@ModelAttribute Dish dish,
                           @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                           @RequestParam("categoryId") Long categoryId) {
        dishService.save(dish, categoryId, imageFile);
        return "redirect:/admin/dishes";
    }

    @GetMapping("/dish/delete/{id}")
    public String deleteDish(@PathVariable Long id) {
        dishService.deleteById(id);
        return "redirect:/admin/dishes";
    }

    // ===== Управление категориями =====

    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/categories";
    }

    @GetMapping("/category/create")
    public String createCategoryForm(Model model) {
        model.addAttribute("category", new Category());
        return "admin/category-form";
    }

    @PostMapping("/category/save")
    public String saveCategory(@ModelAttribute Category category,
                               @RequestParam(value = "imageFile", required = false) MultipartFile imageFile) {
        categoryService.save(category, imageFile);
        return "redirect:/admin/categories";
    }

    @GetMapping("/category/edit/{id}")
    public String editCategoryForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.findById(id));
        return "admin/category-form";
    }

    @GetMapping("/category/delete/{id}")
    public String deleteCategory(@PathVariable Long id) {
        categoryService.deleteById(id);
        return "redirect:/admin/categories";
    }
}