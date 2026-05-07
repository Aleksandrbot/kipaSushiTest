package com.kipasushi.controller;

import com.kipasushi.model.Category;
import com.kipasushi.model.Dish;
import com.kipasushi.model.Order;
import com.kipasushi.repository.CategoryRepository;
import com.kipasushi.util.OrderStatus;
import com.kipasushi.repository.DishRepository;
import com.kipasushi.repository.OrderRepository;
import com.kipasushi.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

//управление заказами + CRUD блюд

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final OrderRepository orderRepository;
    private final DishRepository dishRepository;
    private final FileStorageService fileStorageService;
    private final CategoryRepository categoryRepository;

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

        // Разрешаем сортировку только по createdAt и status
        if (!sortBy.equals("createdAt") && !sortBy.equals("status")) {
            sortBy = "createdAt";
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Order> orderPage;

        if (status != null && !status.isEmpty()) {
            OrderStatus orderStatus = OrderStatus.valueOf(status);
            orderPage = orderRepository.findByStatus(orderStatus, pageable);
            model.addAttribute("currentStatus", status);
        } else {
            // Если сортировка по статусу - используем логичный порядок с направлением
            if (sortBy.equals("status")) {
                if (direction.equals("asc")) {
                    orderPage = orderRepository.findAllOrderByStatusAsc(pageable);
                } else {
                    orderPage = orderRepository.findAllOrderByStatusDesc(pageable);
                }
            } else {
                // Сортировка по дате
                Sort sort = direction.equals("asc") ? Sort.by("createdAt").ascending() : Sort.by("createdAt").descending();
                pageable = PageRequest.of(page, size, sort);
                orderPage = orderRepository.findAll(pageable);
            }
            model.addAttribute("currentStatus", "");
        }

        model.addAttribute("orders", orderPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", orderPage.getTotalPages());
        model.addAttribute("totalItems", orderPage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);
        model.addAttribute("statuses", OrderStatus.values());

        return "admin/orders";
    }

    @PostMapping("/order/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        Order order = orderRepository.findById(id).orElseThrow();
        order.setStatus(status);
        orderRepository.save(order);
        return "redirect:/admin/orders";
    }

    @GetMapping("/order/{id}")
    public String orderDetails(@PathVariable Long id, Model model) {
        Order order = orderRepository.findById(id).orElseThrow();
        model.addAttribute("order", order);
        return "admin/order-details";
    }

    // ===== Управление меню (CRUD) =====
    @PostMapping("/dish/save")
    public String saveDish(@ModelAttribute Dish dish,
                           @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                           @RequestParam("categoryId") Long categoryId) {
        try {
            if (imageFile != null && !imageFile.isEmpty()) {
                String imagePath = fileStorageService.saveImage(imageFile);
                dish.setImagePath(imagePath);
            }
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new RuntimeException("Категория не найдена"));
            dish.setCategory(category);
            dishRepository.save(dish);
            return "redirect:/admin/dishes";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/admin/dishes?error=true";
        }
    }

    @GetMapping("/dish/delete/{id}")
    public String deleteDish(@PathVariable Long id) {
        dishRepository.deleteById(id);
        return "redirect:/admin/dishes";
    }

    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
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
        if (imageFile != null && !imageFile.isEmpty()) {
            String imagePath = fileStorageService.saveImage(imageFile);
            category.setImagePath(imagePath);
        }
        categoryRepository.save(category);
        return "redirect:/admin/categories";
    }

    @GetMapping("/category/edit/{id}")
    public String editCategoryForm(@PathVariable Long id, Model model) {
        Category category = categoryRepository.findById(id).orElseThrow();
        model.addAttribute("category", category);
        return "admin/category-form";
    }

    @GetMapping("/category/delete/{id}")
    public String deleteCategory(@PathVariable Long id) {
        categoryRepository.deleteById(id);
        return "redirect:/admin/categories";
    }

    // Управление блюдами
    @GetMapping("/dishes")
    public String dishes(Model model) {
        model.addAttribute("dishes", dishRepository.findAll());
        return "admin/dishes";
    }

    @GetMapping("/dish/create")
    public String createDishForm(Model model) {
        model.addAttribute("dish", new Dish());
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/dish-form";
    }

    @GetMapping("/dish/edit/{id}")
    public String editDishForm(@PathVariable Long id, Model model) {
        Dish dish = dishRepository.findById(id).orElseThrow();
        model.addAttribute("dish", dish);
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/dish-form";
    }

    @GetMapping("/order/delete/{id}")
    public String deleteOrder(@PathVariable Long id) {
        orderRepository.deleteById(id);
        return "redirect:/admin/orders";
    }



}
