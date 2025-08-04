package com.hms.controller;

import com.hms.entity.User;
import com.hms.repository.UserRepository;
import com.hms.util.JwtUtil;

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
@RequestMapping("/auth/login")
public class LoginController {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public LoginController(JwtUtil jwtUtil, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping
    public Mono<ResponseEntity<String>> login(@RequestBody LoginRequest loginRequest) {
        String staffcode = loginRequest.getStaffcode();
        String password = loginRequest.getPassword();

        if (staffcode == null || password == null) {
            return Mono.just(ResponseEntity.badRequest().body("Staffcode and password are required"));
        }

        User user = userRepository.findByStaffcode(staffcode);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return Mono.just(ResponseEntity.status(401).body("Invalid staffcode or password"));
        }

        String token = jwtUtil.generateToken(staffcode, user.getRole());
        return Mono.just(ResponseEntity.ok(token));
    }
}

@Data
class LoginRequest {
    private String staffcode;
    private String password;
}