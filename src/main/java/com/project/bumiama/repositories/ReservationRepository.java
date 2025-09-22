package com.project.bumiama.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.bumiama.models.Reservation;
import com.project.bumiama.models.User;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long>{   
    List<Reservation> findByUser(User user);
    List<Reservation> findByUserId(Long userId);
    List<Reservation> findByPlaceTypeId(Long placeTypeId);
    List<Reservation> findAllByOrderByDateBookAsc();
    List<Reservation> findAllByOrderByDateBookDesc();
    List<Reservation> findAllByOrderByTotalPriceDesc();   
    List<Reservation> findAllByOrderByStatusDesc();   
    List<Reservation> findAllByOrderByStatusAsc();   
//     List<Reservation> findByUserOrderByStatusDesc(User user);   
//     List<Reservation> findByUserOrderByStatusAsc(User user);   
//    List<Reservation> findByUserOrderByDateBookDesc(User user);
    List<Reservation> findByUserNameContainingIgnoreCaseOrUserEmailContainingIgnoreCase(String name, String email);
}