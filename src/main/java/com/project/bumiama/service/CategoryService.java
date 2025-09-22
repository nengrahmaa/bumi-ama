package com.project.bumiama.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.bumiama.models.Category;
import com.project.bumiama.repositories.CategoryRepository;

import jakarta.annotation.PostConstruct;
import java.util.Arrays;

@Service
public class CategoryService {
    @Autowired
    private CategoryRepository categoryRepository;


    public List<Category> getAllCategory(){
        return categoryRepository.findAll();
    }
    
    @PostConstruct
    public void initializeCategories() {
        if (categoryRepository.count() == 0) {
            List<Category> defaultCategories = Arrays.asList(
                    new Category(null, "Bumi Ama Signature", 60000.0, null),
                    new Category(null, "Bumi Ama Heritage", 50000.0, null),
                    new Category(null, "Bumi Ama Classic", 40000.0, null));
            categoryRepository.saveAll(defaultCategories);
        }
    }

    public Category getById(Long id){
        return categoryRepository.findById(id).orElse(null);
    }
}
