package com.project.bumiama.repositories;

import com.project.bumiama.constans.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.bumiama.models.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);

    boolean existsByRole(Role role);

    User findByRole(Role role);

}
