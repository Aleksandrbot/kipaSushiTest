package com.kipasushi.service.impl;

import com.kipasushi.exception.NotFoundException;
import com.kipasushi.model.Category;
import com.kipasushi.repository.CategoryRepository;
import com.kipasushi.service.CategoryService;
import com.kipasushi.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final FileStorageService fileStorageService;

    @Override
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Override
    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Категория не найдена: " + id));
    }

    @Override
    @Transactional
    public Category save(Category category, MultipartFile imageFile) {
        if (imageFile != null && !imageFile.isEmpty()) {
            // при редактировании — удаляем старую картинку
            if (category.getId() != null) {
                Category existing = categoryRepository.findById(category.getId()).orElse(null);
                if (existing != null && existing.getImagePath() != null) {
                    fileStorageService.deleteImage(existing.getImagePath());
                }
            }
            String imagePath = fileStorageService.saveImage(imageFile);
            category.setImagePath(imagePath);
        }

        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Category category = findById(id);
        if (category.getImagePath() != null) {
            fileStorageService.deleteImage(category.getImagePath());
        }
        categoryRepository.deleteById(id);
    }
}