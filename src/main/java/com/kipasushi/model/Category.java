package com.kipasushi.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    private String description;

    private String imagePath;  // ← добавить поле для картинки категории

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)
    @ToString.Exclude  // добавить эту аннотацию
    private List<Dish> dishes = new ArrayList<>();

    // геттеры, сеттеры
}
