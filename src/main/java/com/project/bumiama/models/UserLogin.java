package com.project.bumiama.models;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.project.bumiama.constans.Role;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class UserLogin {
    @Id
    private Long id;

    private String name;

    private String email;

    private String noTelp;

    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    private int saldo;
}
