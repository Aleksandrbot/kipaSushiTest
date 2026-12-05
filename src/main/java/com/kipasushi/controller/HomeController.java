package com.kipasushi.controller;

import com.kipasushi.model.Dish;
import com.kipasushi.repository.DishRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import com.kipasushi.model.Category;
import com.kipasushi.repository.CategoryRepository;
import org.springframework.web.bind.annotation.PathVariable;

//главная страница с меню

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final DishRepository dishRepository;
    private final CategoryRepository categoryRepository;

    // Главная - список категорий
    @GetMapping("/")
    public String home(Model model) {
        List<Category> categories = categoryRepository.findAll();
        model.addAttribute("categories", categories);
        return "index";
    }

    // Блюда по категории
    @GetMapping("/category/{id}")
    public String categoryDishes(@PathVariable Long id, Model model) {
        Category category = categoryRepository.findById(id).orElseThrow();
        List<Dish> dishes = dishRepository.findByCategoryId(id);  // ← используем findByCategoryId

        model.addAttribute("category", category);
        model.addAttribute("dishes", dishes);
        return "category-dishes";
    }
}