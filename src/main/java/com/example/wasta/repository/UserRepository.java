package com.example.wasta.repository;

import com.example.wasta.model.Role;
import com.example.wasta.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRole(Role role);
}
