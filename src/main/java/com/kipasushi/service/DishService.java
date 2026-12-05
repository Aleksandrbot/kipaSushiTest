package com.kipasushi.service;

import com.kipasushi.model.Dish;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DishService {

    List<Dish> findAll();

    Dish findById(Long id);

    List<Dish> findByCategoryId(Long categoryId);

    Dish save(Dish dish, Long categoryId, MultipartFile imageFile);

    void deleteById(Long id);
}