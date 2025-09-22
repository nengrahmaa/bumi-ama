package com.project.bumiama.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.bumiama.models.Category;
import com.project.bumiama.models.PlaceType;

public interface PlaceTypeRepository extends JpaRepository<PlaceType, Long> {

    // boolean existsByNameAndCategoryId(String name, Long categoryId);
    List<PlaceType> findByCategory(Category category);
    List<PlaceType> findByCategoryId(Long categoryId);

    List<PlaceType> findByCategoryNameContainingIgnoreCase(String name);
    PlaceType findByNameAndCategory(String name, Category category);
}
