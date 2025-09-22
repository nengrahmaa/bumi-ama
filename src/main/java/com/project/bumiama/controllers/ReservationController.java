package com.project.bumiama.controllers;

import com.project.bumiama.constans.Role;
import com.project.bumiama.models.Category;
import com.project.bumiama.models.PlaceType;
import com.project.bumiama.models.Reservation;
import com.project.bumiama.models.User;
import com.project.bumiama.models.UserLogin;
// import com.project.bumiama.models.UserLogin;
import com.project.bumiama.repositories.CategoryRepository;
import com.project.bumiama.repositories.LoginRepository;
// import com.project.bumiama.repositories.LoginRepository;
import com.project.bumiama.repositories.PlaceTypeRepository;
import com.project.bumiama.repositories.ReservationRepository;
import com.project.bumiama.repositories.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestParam;
// import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.validation.Valid;

// import java.time.LocalDate;
// import java.util.ArrayList;
import java.util.List;

@Controller
public class ReservationController {
    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private PlaceTypeRepository placeTypeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LoginRepository loginRepository;

    @GetMapping("/reservation")
    public String addReservation(Model model) {
        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }

        User user = userRepository.getReferenceById(userLogins.get(0).getId());
        if (user == null) {
            model.addAttribute("errorMessage", "User tidak ditemukan.");
            return "error";
        }

        List<Category> categories = categoryRepository.findAll();
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        model.addAttribute("categories", categories);
        model.addAttribute("reservation", reservation);

        return "reservation";
    }

    @GetMapping("/placeTypes/category/{categoryId}")
    @ResponseBody
    public List<PlaceType> getPlaceTypesByCategory(@PathVariable("categoryId") Long categoryId) {
        return placeTypeRepository.findByCategoryId(categoryId);
    }

    @PostMapping("/reservation")
    public String createReservation(@Valid @ModelAttribute("reservation") Reservation reservation,
            BindingResult bindingResult, Model model) {
        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("errorMessage", "Form tidak valid!");
            List<Category> categories = categoryRepository.findAll();
            model.addAttribute("categories", categories);
            model.addAttribute("reservation", reservation); 

            return "reservation";
        }

        User user = userRepository.getReferenceById(userLogins.get(0).getId());
        reservation.setUser(user);

        PlaceType placeType = placeTypeRepository.findById(reservation.getPlaceType().getId())
                .orElseThrow(() -> new IllegalArgumentException("Tipe tempat tidak ditemukan"));

        int totalGuests = reservation.getAdults() + reservation.getChild();
        int totalAdults = reservation.getAdults();
        int totalChildren = reservation.getChild();

        Double adultPrice = placeType.getCategory().getPrice();
        Double childPrice = adultPrice / 2;

        Double totalPrice = (adultPrice * totalAdults) + (childPrice * totalChildren);

        if (placeType.getCapacity() == 0 || placeType.getCapacity() < totalGuests) {
            model.addAttribute("errorMessage", "Kapasitas tempat tidak mencukupi!");
            List<Category> categories = categoryRepository.findAll();
            model.addAttribute("categories", categories);
            model.addAttribute("reservation", reservation); 

            return "reservation";
        }

        placeType.setCapacity(placeType.getCapacity() - totalGuests);
        reservation.setTotalPrice(totalPrice);
        reservation.setPlaceType(placeType);

        reservation.setStatus("PENDING");
        reservationRepository.save(reservation);
        placeTypeRepository.save(placeType);

        return "redirect:/invoice/" + reservation.getId();
    }

    @GetMapping("/invoice/{reservationId}")
    public String getInvoice(@PathVariable("reservationId") Long reservationId, Model model) {
        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }

        Reservation reservation = reservationRepository.findById(reservationId).orElse(null);
        model.addAttribute("reservation", reservation);
        return "invoice";
    }

    @PostMapping("/payment/{reservationId}")
    public String processPayment(@PathVariable Long reservationId, Model model) {
        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservasi tidak ditemukan"));

        User user = userRepository.getReferenceById(userLogins.get(0).getId());
        Double tamp = reservation.getTotalPrice();
        int saldo = user.getSaldo();

        int totalGuests = reservation.getAdults() + reservation.getChild();
        PlaceType placeType = reservation.getPlaceType();

        if (saldo >= tamp) {
            int total = saldo - (int) Math.round(tamp);

            userLogins.get(0).setSaldo(total);
            loginRepository.save(userLogins.get(0));

            user.setSaldo(userLogins.get(0).getSaldo());
            userRepository.save(user);

            try {
                User admin = userRepository.findByRole(Role.ADMIN);
                admin.setSaldo(admin.getSaldo() + (int) Math.round(tamp));
                userRepository.save(admin);
            } catch (Exception e) {
                model.addAttribute("error", "Admin tidak ditemukan. Saldo admin tidak diperbarui.");
            }

            reservation.setStatus("PAID");
            reservationRepository.save(reservation);
            model.addAttribute("message", "Pembayaran berhasil.");
        } else {
            if (placeType != null) {
                placeType.setCapacity(placeType.getCapacity() + totalGuests);
                placeTypeRepository.save(placeType);
            }
            reservationRepository.delete(reservation);
            return "redirect:/gagal-payment";
        }

        return "redirect:/suc-payment";
    }

    @PostMapping("/cancelPay/{reservationId}")
    public String cancelPayment(@PathVariable Long reservationId, Model model) {
        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservasi tidak ditemukan"));

        int totalGuests = reservation.getAdults() + reservation.getChild();
        PlaceType placeType = reservation.getPlaceType();

        if (placeType != null) {
            placeType.setCapacity(placeType.getCapacity() + totalGuests);
            placeTypeRepository.save(placeType);
        }

        reservationRepository.delete(reservation);
        return "redirect:/gagal-payment";
    }

    @GetMapping("/gagal-payment")
    public String pageCancel(Model model) {
        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }

        UserLogin loggedInUser = loginRepository.findAll().get(0); // Sesuaikan dengan logika login session
        model.addAttribute("user", loggedInUser);
        return "payment-failed";
    }

    @GetMapping("/suc-payment")
    public String pageSuccsess(Model model) {
        List<UserLogin> userLogins = loginRepository.findAll();
        if (userLogins.isEmpty()) {
            return "redirect:/";
        }

        UserLogin loggedInUser = loginRepository.findAll().get(0); // Sesuaikan dengan logika login session
        model.addAttribute("user", loggedInUser);
        return "payment-succsess";
    }

}
