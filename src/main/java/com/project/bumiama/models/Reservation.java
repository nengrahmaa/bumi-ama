package com.project.bumiama.models;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.annotation.Transient;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalTime timeBook;

    private LocalDate dateBook;

    private int adults;
    private int child;

    private Double totalPrice;
    private String status;

    @Transient 
    private boolean canComplete;

    @ManyToOne
    @JoinColumn(name = "place_type_id")
    private PlaceType placeType;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public boolean isCanComplete() {
        return dateBook.isEqual(LocalDate.now());
    }

    public void setCanComplete(boolean canComplete) {
        this.canComplete = canComplete;
    }

}
