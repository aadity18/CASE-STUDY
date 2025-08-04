package com.hms.controller;

import com.hms.entity.User;
import com.hms.repository.UserRepository;

import lombok.Data;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/auth/register")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping
    public Mono<ResponseEntity<String>> register(@RequestBody RegisterRequest registerRequest) {
        String staffcode = registerRequest.getStaffcode();
        String role = registerRequest.getRole();
        String password = registerRequest.getPassword();

        if (staffcode == null || role == null || password == null) {
            return Mono.just(ResponseEntity.badRequest().body("Staffcode, role, and password are required"));
        }

        if (!role.equals("OWNER") && !role.equals("MANAGER") && !role.equals("RECEPTIONIST")) {
            return Mono.just(ResponseEntity.badRequest().body("Invalid role"));
        }

        if (userRepository.findByStaffcode(staffcode) != null) {
            return Mono.just(ResponseEntity.badRequest().body("Staffcode already exists"));
        }

        User user = new User(staffcode, passwordEncoder.encode(password), role);
        userRepository.save(user);
        return Mono.just(ResponseEntity.ok("User registered successfully"));
    }
}

@Data
class RegisterRequest {
    private String staffcode;
    private String role;
    private String password;
}