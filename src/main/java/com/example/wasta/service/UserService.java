package com.example.wasta.service;

import com.example.wasta.dto.LoginDto;
import com.example.wasta.dto.RegisterDto;
import com.example.wasta.model.Role;
import com.example.wasta.model.User;
import com.example.wasta.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    @Transactional
    public String register(RegisterDto dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            return "Passwords do not match.";
        }
        String email = dto.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            return "An account with this email already exists.";
        }

        User user = new User(dto.getName().trim(), email, hashPassword(dto.getPassword()));
        userRepository.save(user);
        activityLogService.log(user, "Registered", user.getKarma());
        return null;
    }

    public User login(LoginDto dto) {
        User user = userRepository.findByEmail(dto.getEmail().trim().toLowerCase());
        if (user == null) {
            return null;
        }
        if (!user.isActive()) {
            return null;
        }
        if (!user.getPassword().equals(hashPassword(dto.getPassword()))) {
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
