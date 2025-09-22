package com.project.bumiama.controllers;

import com.project.bumiama.models.User;
import com.project.bumiama.models.UserLogin;
import com.project.bumiama.repositories.LoginRepository;
import com.project.bumiama.repositories.ReservationRepository;
import com.project.bumiama.repositories.UserRepository;
import com.project.bumiama.constans.Role;

import jakarta.validation.Valid;

import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/users")
public class UserController {
    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LoginRepository loginRepository;

    // Menampilkan form registrasi
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "in-up/register";
    }

    // Proses registrasi
    @PostMapping("/register")
    public String register(@ModelAttribute("user") @Valid User user, Model model) {
        if (userRepository.findByEmail(user.getEmail()) != null) {
            model.addAttribute("errorMessage", "Email sudah terdaftar!");
            return "in-up/register";
        }

        user.setRole(Role.USER);
        user.setSaldo(0);
        userRepository.save(user);

        return "redirect:/users/login";
    }

    // Tampilkan form login
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        loginRepository.deleteAll();
        User user = new User();
        model.addAttribute("login", user);
        model.addAttribute("errorMessage", null);
        return "in-up/login";
    }

    // Proses login
    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password, Model model) {
        User user = userRepository.findByEmail(email);

        if (user == null) {
            model.addAttribute("errorMessage", "Email tidak terdaftar. Silakan cek kembali atau daftar.");
            return "in-up/login"; 
        }

        if (!user.getPassword().equals(password)) { 
            model.addAttribute("errorMessage", "Password salah. Silakan coba lagi.");
            return "in-up/login"; 
        }

        // Simpan data login ke dalam UserLogin
        UserLogin userLogin = new UserLogin();
        userLogin.setId(user.getId());
        userLogin.setName(user.getName());
        userLogin.setEmail(user.getEmail());
        userLogin.setNoTelp(user.getNoTelp());
        userLogin.setPassword(user.getPassword()); 
        userLogin.setRole(user.getRole());
        userLogin.setSaldo(user.getSaldo());

        loginRepository.deleteAll();
        loginRepository.save(userLogin);

        if (user.getRole().equals(Role.ADMIN)) {
            return "redirect:/admin/dashboard"; 
        } else {
            model.addAttribute("user", userLogin);
            return "redirect:/users/dashboard"; 
        }
    }

    @GetMapping("/profile/{id}")
    public String showProfile(@PathVariable Long id, Model model) {
        List<UserLogin> users = loginRepository.findAll();
        if (users.isEmpty()) {
            return "redirect:/";
        }

        User user = userRepository.getReferenceById(users.get(0).getId());
        if (user == null) {
            model.addAttribute("error", "Pengguna tidak ditemukan.");
            return "redirect:/";
        }
        model.addAttribute("reservation", reservationRepository.findByUser(user));
        model.addAttribute("user", user);

        model.addAttribute("success", "Transaksi Berhasil.");
        return "profile";
    }

    // Tampilkan dashboard
    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }

        UserLogin loggedInUser = loginRepository.findAll().get(0); // Sesuaikan dengan logika login session
        model.addAttribute("user", loggedInUser);
        return "home";
    }

    @GetMapping("/logout")
    public String logout(Model model) {
        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }

        loginRepository.deleteAll();
        return "redirect:/";
    }

    @GetMapping("/update-user/{id}")
    public String updateBuku(@PathVariable(value = "id") Long id, Model model) {
        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }

        User users = userRepository.findById(id).orElse(null);
        if (users != null) {
            model.addAttribute("user", users);
            return "profile";
        } else {
            model.addAttribute("errorMessage", "Pengguna tidak ditemukan.");
            return "redirect:/";
        }
    }

    @PostMapping("/update-user/{id}")
    public String updateUser(@PathVariable Long id, @ModelAttribute("user") User updatedUser, Model model) {
        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }

        User cekUser = userRepository.findById(id).orElse(null);

        if (cekUser != null) {
            cekUser.setName(updatedUser.getName());
            cekUser.setNoTelp(updatedUser.getNoTelp());
            cekUser.setPassword(updatedUser.getPassword());

            userRepository.save(cekUser);
            return "redirect:/users/profile/{id}";
        } else {
            model.addAttribute("errorMessage", "Pengguna tidak ditemukan.");
            return "redirect:/";
        }
    }

    @PostMapping("/topup")
    public String tambahSaldo(@RequestParam(name = "saldo") int saldo, Model model,
            RedirectAttributes redirectAttributes) {
        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }

        UserLogin userLogin = userLogins.get(0);

        if (saldo <= 0) {
            redirectAttributes.addFlashAttribute("error", "Terjadi kesalahan saat melakukan top-up.");
            return "redirect:/users/profile/" + userLogin.getId();
        }

        User user = userRepository.findById(userLogin.getId()).orElse(null);
        if (user != null) {
            userLogin.setSaldo(userLogin.getSaldo() + saldo);
            loginRepository.save(userLogin);
            user.setSaldo(user.getSaldo() + saldo);
            userRepository.save(user);
            redirectAttributes.addFlashAttribute("success", "Top-Up berhasil! Saldo baru Anda: Rp " + user.getSaldo());

        }

        return "redirect:/users/profile/" + userLogin.getId(); 
    }

}
