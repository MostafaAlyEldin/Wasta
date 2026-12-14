package com.example.wasta.service;

import com.example.wasta.model.Role;
import com.example.wasta.model.User;
import com.example.wasta.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.security.MessageDigest;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;

    public UserService(UserRepository userRepository, ActivityLogService activityLogService) {
        this.userRepository = userRepository;
        this.activityLogService = activityLogService;
    }

    public String register(String name, String email, String password, String confirmPassword) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            return "All fields are required.";
        }
        if (password.length() < 6) {
            return "Password must be at least 6 characters.";
        }
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match.";
        }
        email = email.trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            return "An account with this email already exists.";
        }

        User user = new User(name.trim(), email, hashPassword(password));
        userRepository.save(user);
        activityLogService.log(user, "Registered", user.getKarma());
        return null;
    }

    public User login(String email, String password) {
        User user = userRepository.findByEmail(email.trim().toLowerCase());
        if (user == null) {
            return null;
        }
        if (!user.isActive()) {
            return null;
        }
        if (!user.getPassword().equals(hashPassword(password))) {
            return null;
        }
        return user;
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public List<User> findAllStudents() {
        return userRepository.findByRole(Role.STUDENT);
    }

    public void save(User user) {
        userRepository.save(user);
    }

    public String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes());
            StringBuilder result = new StringBuilder();
            for (byte b : bytes) {
                result.append(String.format("%02x", b));
            }
            return result.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
