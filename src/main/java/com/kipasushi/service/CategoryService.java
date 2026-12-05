package com.kipasushi.service;

import com.kipasushi.model.Category;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CategoryService {

    List<Category> findAll();

    Category findById(Long id);

    Category save(Category category, MultipartFile imageFile);

    void deleteById(Long id);
}