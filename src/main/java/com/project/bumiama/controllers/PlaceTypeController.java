package com.project.bumiama.controllers;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import com.project.bumiama.models.Category;
import com.project.bumiama.models.PlaceType;
import com.project.bumiama.models.Reservation;
import com.project.bumiama.models.User;
import com.project.bumiama.models.UserLogin;
import com.project.bumiama.repositories.CategoryRepository;
import com.project.bumiama.repositories.LoginRepository;
import com.project.bumiama.repositories.PlaceTypeRepository;
import com.project.bumiama.repositories.UserRepository;
import com.project.bumiama.service.CategoryService;

import jakarta.validation.Valid;

@Controller
public class PlaceTypeController {
    @Autowired
    private PlaceTypeRepository placeTypeRepository;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private LoginRepository loginRepository;

    @Autowired
    private UserRepository userRepository;

    // FOR START
    @GetMapping("/")
    public String welcome(Model model) {
        return "bumiama";
    }

    // Read placetype
    @GetMapping("/admin/list-placetype")
    public String listPlaceType(@RequestParam(value = "categoryName", required = false) String categoryName,
            Model model) {
        List<PlaceType> placeTypes;

        if (categoryName != null && !categoryName.isEmpty()) {
            placeTypes = placeTypeRepository.findByCategoryNameContainingIgnoreCase(categoryName);
        } else {
            placeTypes = placeTypeRepository.findAll();
        }

        List<UserLogin> loggedInUsers = loginRepository.findAll();
        if (loggedInUsers.isEmpty()) {
            return "redirect:/";
        }
        UserLogin loggedInUser = loggedInUsers.get(0);

        model.addAttribute("user", loggedInUser);
        model.addAttribute("typeList", placeTypes);
        model.addAttribute("categoryName", categoryName); // Add search query to retain it in the search box

        return "admin/type-list";
    }

    // create untuk di admin
    @GetMapping("/add-placeType")
    public String addPlaceType(Model model) {
        List<UserLogin> loggedInUsers = loginRepository.findAll();
        if (loggedInUsers.isEmpty()) {
            return "redirect:/";
        }

        PlaceType tipe = new PlaceType();
        List<Category> ctg = categoryService.getAllCategory();
        model.addAttribute("placeType", tipe);
        model.addAttribute("categories", ctg);
        return "admin/add-placeType";
    }

    // save add di admin
    @PostMapping("/save-placetype")
    public String savePlaceType(
            @ModelAttribute("placeType") @Valid PlaceType placeType,
            BindingResult result,
            @RequestParam("categoryId") Long categoryId,
            @RequestPart("file") MultipartFile file,
            Model model) {
        List<UserLogin> loggedInUsers = loginRepository.findAll();
        if (loggedInUsers.isEmpty()) {
            return "redirect:/";
        }

        if (result.hasErrors()) {
            List<Category> categories = categoryService.getAllCategory();
            model.addAttribute("categories", categories);
            return "admin/add-placeType";
        }

        Category category = categoryService.getById(categoryId);
        PlaceType existingPlaceType = placeTypeRepository.findByNameAndCategory(placeType.getName(), category);
        if (existingPlaceType != null) {
            model.addAttribute("errorMessage", "A place type with this name already exists in the selected category.");
            List<Category> categories = categoryService.getAllCategory();
            model.addAttribute("categories", categories);
            return "admin/add-placeType";
        }

        // Validasi file
        if (file == null || file.isEmpty() || !file.getOriginalFilename().contains(".")) {
            model.addAttribute("errorMessage", "Please upload a valid image.");
            List<Category> categories = categoryService.getAllCategory();
            model.addAttribute("categories", categories);
            return "admin/add-placeType";
        }

        try {
            String fileName = UUID.randomUUID().toString() + "." + file.getOriginalFilename().split("\\.")[1];
            String baseDirectory = System.getProperty("user.dir") + "/src/main/resources/static/images/";
            file.transferTo(new File(baseDirectory + fileName));

            String url = "/images/" + fileName;
            placeType.setImage(url);
        } catch (IOException e) {
            model.addAttribute("errorMessage", "File upload failed. Please try again.");
            return "admin/add-placeType";
        }

        placeType.setCategory(category);
        placeTypeRepository.save(placeType);

        return "redirect:/admin/list-placetype";
    }

    @GetMapping("/edit-placeType")
    public String showEditPlaceTypeForm(@RequestParam("id") Long id, Model model) {
        List<UserLogin> loggedInUsers = loginRepository.findAll();
        if (loggedInUsers.isEmpty()) {
            return "redirect:/";
        }
        PlaceType placeType = placeTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PlaceType not found"));

        List<Category> categories = categoryService.getAllCategory();

        model.addAttribute("placeType", placeType);
        model.addAttribute("categories", categories);
        return "admin/edit-placeType";
    }

    @PostMapping("/save-edittipe")
    public String updatePlaceType(
            @Valid @ModelAttribute("placeType") PlaceType placeType,
            BindingResult result,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "file", required = false) MultipartFile file,
            Model model) {
        List<UserLogin> loggedInUsers = loginRepository.findAll();
        if (loggedInUsers.isEmpty()) {
            return "redirect:/";
        }

        if (result.hasErrors()) {
            List<Category> categories = categoryService.getAllCategory();
            model.addAttribute("categories", categories);
            return "admin/edit-placeType";
        }

        PlaceType existingPlaceType = placeTypeRepository.findById(placeType.getId())
                .orElseThrow(() -> new RuntimeException("PlaceType not found"));

        if (file != null && !file.isEmpty()) {
            try {
                String fileName = UUID.randomUUID().toString() + "." + file.getOriginalFilename().split("\\.")[1];
                String baseDirectory = System.getProperty("user.dir") + "/src/main/resources/static/images/";
                file.transferTo(new File(baseDirectory + fileName));

                String url = "/images/" + fileName;
                placeType.setImage(url);
            } catch (IOException e) {
                model.addAttribute("errorMessage", "Failed to upload image.");
                return "admin/edit-placeType";
            }
        } else {
            placeType.setImage(existingPlaceType.getImage()); // Pertahankan gambar lama
        }

        placeType.setCategory(categoryService.getById(categoryId));
        placeTypeRepository.save(placeType);
        return "redirect:/admin/list-placetype";
    }

    // UNTUK USERRR
    @GetMapping("/placeType")
    public String getPlaceTypes(@RequestParam(value = "category", required = false) String categoryName, Model model) {
        List<UserLogin> cek = loginRepository.findAll();
        if (cek.isEmpty()) {
            return "redirect:/";
        }

        List<PlaceType> placeTypes;
        List<Category> categories = categoryRepository.findAll();
        UserLogin loggedInUser = loginRepository.findAll().get(0);
        model.addAttribute("user", loggedInUser);

        if (categoryName != null && !categoryName.isEmpty()) {
            Category category = categoryRepository.findByName(categoryName);
            if (category != null) {
                placeTypes = placeTypeRepository.findByCategory(category);
                model.addAttribute("selectedCategory", categoryName);
            } else {
                placeTypes = placeTypeRepository.findAll();
                model.addAttribute("errorMessage", "Kategori tidak ditemukan.");
                model.addAttribute("selectedCategory", null);
            }
        } else {
            placeTypes = placeTypeRepository.findAll();
            model.addAttribute("selectedCategory", null);
        }

        model.addAttribute("categories", categories);
        model.addAttribute("filteredPlaceTypes", placeTypes);
        return "outlet";
    }

    @GetMapping("/placeType/{id}")
    public String getPlaceTypeDetail(@PathVariable("id") Long id, Model model) {
        PlaceType placeType = placeTypeRepository.findById(id).orElse(null);
        if (placeType == null) {
            model.addAttribute("errorMessage", "Tempat tidak ditemukan.");
            return "error";
        }

        // Ambil login data
        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }

        User user = userRepository.findById(userLogins.get(0).getId()).orElse(null);
        if (user == null) {
            model.addAttribute("errorMessage", "Pengguna tidak ditemukan.");
            return "error";
        }

        List<Category> categories = categoryRepository.findAll();
        List<PlaceType> placeTypes = placeTypeRepository.findAll();

        model.addAttribute("categories", categories);
        model.addAttribute("placeType", placeType);
        model.addAttribute("placeTypes", placeTypes);
        model.addAttribute("user", user);

        return "placetype-detail";
    }

    @GetMapping("/delete-type/{id}")
    public String deletePlaceType(@PathVariable("id") Long id, Model model) {
        List<UserLogin> loggedInUsers = loginRepository.findAll();
        if (loggedInUsers.isEmpty()) {
            return "redirect:/";
        }

        PlaceType placeType = placeTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PlaceType not found"));

        placeTypeRepository.delete(placeType);

        return "redirect:/admin/list-placetype";
    }

    @GetMapping("/reservation-place")
    public String addReservation(@RequestParam("categoryId") Long categoryId,
            @RequestParam("placeTypeId") Long placeTypeId,
            Model model) {

        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }
        User user = userRepository.getReferenceById(userLogins.get(0).getId());
        if (user == null) {
            model.addAttribute("errorMessage", "User tidak ditemukan.");
            return "error";
        }

        Category category = categoryRepository.findById(categoryId).orElse(null);
        if (category == null) {
            model.addAttribute("errorMessage", "Kategori tidak ditemukan.");
            return "reservation";
        }

        PlaceType placeType = placeTypeRepository.findById(placeTypeId).orElse(null);
        if (placeType == null) {
            model.addAttribute("errorMessage", "Tipe tempat tidak ditemukan.");
            return "reservation";
        }

        List<Category> categories = categoryRepository.findAll();
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setPlaceType(placeType);

        model.addAttribute("categories", categories);
        model.addAttribute("reservation", reservation);

        return "reservation";
    }

    // ----- random ------
    @GetMapping("/menu")
    public String menu(Model model) {
        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }

        UserLogin loggedInUser = loginRepository.findAll().get(0); // Sesuaikan dengan logika login session
        model.addAttribute("user", loggedInUser);
        return "menu";
    }

    @GetMapping("/about")
    public String about(Model model) {
        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }

        UserLogin loggedInUser = loginRepository.findAll().get(0); // Sesuaikan dengan logika login session
        model.addAttribute("user", loggedInUser);
        return "about";
    }

}
