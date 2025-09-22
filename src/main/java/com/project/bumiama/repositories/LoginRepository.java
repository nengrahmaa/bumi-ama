package com.project.bumiama.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.bumiama.models.UserLogin;

@Repository
public interface LoginRepository extends JpaRepository<UserLogin, Long> {
}
