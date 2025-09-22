package com.project.bumiama.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.bumiama.constans.Role;
import com.project.bumiama.models.User;
import com.project.bumiama.repositories.UserRepository;

import jakarta.annotation.PostConstruct;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @PostConstruct
    public void initAdmin() {
        createAdminUser();
    }

    public void createAdminUser() {
        if (!userRepository.existsByRole(Role.ADMIN)) {
            User adminUser = new User();
            adminUser.setName("Neng Rahmawati");
            adminUser.setEmail("adminbumiama@gmail.com");
            adminUser.setNoTelp("083877500414");
            adminUser.setPassword("bumiama"); 
            adminUser.setSaldo(0);
            adminUser.setRole(Role.ADMIN);
            userRepository.save(adminUser);
        }
    }
}
