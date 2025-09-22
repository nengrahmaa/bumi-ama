package com.project.bumiama.controllers;

import com.project.bumiama.models.Category;
import com.project.bumiama.models.UserLogin;
import com.project.bumiama.repositories.LoginRepository;
import com.project.bumiama.service.CategoryService;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private LoginRepository loginRepository;

    @GetMapping("/admin/categories")
    public String listCategories(Model model) {
        List<Category> categories = categoryService.getAllCategory();
        List<UserLogin> loggedInUsers = loginRepository.findAll();
        if (loggedInUsers.isEmpty()) {
            return "redirect:/";
        }
        UserLogin loggedInUser = loggedInUsers.get(0); 
        model.addAttribute("user", loggedInUser);
        model.addAttribute("categories", categories);
        return "admin/category-list";
    }
}
