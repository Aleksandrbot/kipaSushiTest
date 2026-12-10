package com.kipasushi.service.impl;

import com.kipasushi.exception.NotFoundException;
import com.kipasushi.model.Category;
import com.kipasushi.model.Dish;
import com.kipasushi.repository.CategoryRepository;
import com.kipasushi.repository.DishRepository;
import com.kipasushi.service.DishService;
import com.kipasushi.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DishServiceImpl implements DishService {

    private final DishRepository dishRepository;
    private final CategoryRepository categoryRepository;
    private final FileStorageService fileStorageService;

    @Override
    public List<Dish> findAll() {
        return dishRepository.findAll();
    }

    @Override
    public Dish findById(Long id) {
        return dishRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Блюдо не найдено: " + id));
    }

    @Override
    public List<Dish> findByCategoryId(Long categoryId) {
        return dishRepository.findByCategoryId(categoryId);
    }

    @Override
    @Transactional
    public Dish save(Dish dish, Long categoryId, MultipartFile imageFile) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Категория не найдена: " + categoryId));

        if (imageFile != null && !imageFile.isEmpty()) {
            // если редактируем и есть старая картинка — удаляем её
            if (dish.getId() != null) {
                Dish existing = dishRepository.findById(dish.getId()).orElse(null);
                if (existing != null && existing.getImagePath() != null) {
                    fileStorageService.deleteImage(existing.getImagePath());
                }
            }
            String imagePath = fileStorageService.saveImage(imageFile);
            dish.setImagePath(imagePath);
        }

        return dishRepository.save(dish);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Dish dish = findById(id);
        if (dish.getImagePath() != null) {
            fileStorageService.deleteImage(dish.getImagePath());
        }
        dishRepository.deleteById(id);
    }
}
