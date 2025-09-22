package com.project.bumiama.controllers;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

// import java.util.List;

// import java.util.List;

// import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

// import com.project.bumiama.models.Reservation;

// import com.project.bumiama.models.User;
// import com.project.bumiama.models.Menu;
// import com.project.bumiama.repositories.MenuRepository;
// import com.project.bumiama.repositories.PaymentRepository;
// import com.project.bumiama.repositories.PlaceTypeRepository;
// import com.project.bumiama.repositories.UserRepository;
// import com.project.bumiama.repositories.ReservationRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RequestParam;
// import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestParam;

import com.project.bumiama.models.Reservation;
import com.project.bumiama.models.User;
import com.project.bumiama.models.UserLogin;
import com.project.bumiama.repositories.LoginRepository;
import com.project.bumiama.repositories.ReservationRepository;
import com.project.bumiama.repositories.UserRepository;

@Controller
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private LoginRepository loginRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ReservationRepository reservationRepository;

    // =============== setelah login admin ===================
    @GetMapping("/dashboard")
    public String home(Model model) {
        List<UserLogin> loggedInUsers = loginRepository.findAll();
        if (loggedInUsers.isEmpty()) {
            return "redirect:/";
        }
        UserLogin loggedInUser = loggedInUsers.get(0); // Sesuaikan logika ini sesuai kebutuhan
        model.addAttribute("user", loggedInUser);
        return "admin/admin";
    }

    @GetMapping("/reservations")
    public String sortReservations(@RequestParam(value = "sortBy", defaultValue = "dateDesc") String sortBy,
            Model model) {
        List<UserLogin> users = loginRepository.findAll();
        if (users.isEmpty()) {
            return "redirect:/";
        }
        User user = userRepository.getReferenceById(users.get(0).getId());

        List<Reservation> reservations;

        if ("dateAsc".equals(sortBy)) {
            reservations = reservationRepository.findAllByOrderByDateBookAsc();
        } else if ("dateDesc".equals(sortBy)) {
            reservations = reservationRepository.findAllByOrderByDateBookDesc();
        } else if ("priceDesc".equals(sortBy)) {
            reservations = reservationRepository.findAllByOrderByTotalPriceDesc();
        } else if ("paid".equals(sortBy)) {
            reservations = reservationRepository.findAllByOrderByStatusDesc();
        } else if ("completed".equals(sortBy)) {
            reservations = reservationRepository.findAllByOrderByStatusAsc();
        } else {
            reservations = reservationRepository.findAllByOrderByDateBookAsc(); // Default sorting
        }

        for (Reservation reservation : reservations) {
            boolean canComplete = reservation.getDateBook().isEqual(LocalDate.now());
            reservation.setCanComplete(canComplete);
        }

        model.addAttribute("user", user);
        model.addAttribute("reservations", reservations);
        model.addAttribute("sortBy", sortBy); // Menambahkan sortBy ke model
        return "admin/reserve-list";
    }

    @PostMapping("/completeReservation/{id}")
    public String completeReservation(@PathVariable Long id) {
        Reservation reservation = reservationRepository.getReferenceById(id);
        if (reservation != null) {
            if (reservation.getDateBook().isEqual(LocalDate.now()) && reservation.getStatus().equals("PAID")) {
                int tamp = reservation.getAdults() + reservation.getChild();
                reservation.getPlaceType().setCapacity(reservation.getPlaceType().getCapacity() + tamp);
                reservation.setStatus("COMPLETED");
                reservationRepository.save(reservation);
            }
        }
        return "redirect:/admin/reservations";
    }

    @GetMapping("/customer")
    public String searchUsers(
            @RequestParam(value = "search", required = false) String search,
            Model model) {
        List<UserLogin> loggedInUsers = loginRepository.findAll();
        if (loggedInUsers.isEmpty()) {
            return "redirect:/";
        }
        UserLogin loggedInUser = loggedInUsers.get(0); 
        List<Reservation> reservations;

        if (search != null && !search.isEmpty()) {
            reservations = reservationRepository
                    .findByUserNameContainingIgnoreCaseOrUserEmailContainingIgnoreCase(search, search);
        } else {
            reservations = reservationRepository.findAll();
        }

        Map<Long, Reservation> uniqueReservations = new HashMap<>();
        for (Reservation reservation : reservations) {
            uniqueReservations.putIfAbsent(reservation.getUser().getId(), reservation);
        }

        model.addAttribute("user", loggedInUser);
        model.addAttribute("reservasi", uniqueReservations.values());
        model.addAttribute("search", search);
        return "admin/user-list";
    }

}