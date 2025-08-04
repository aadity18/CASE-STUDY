package com.hms.controller;

import com.hms.entity.User;
import com.hms.repository.UserRepository;
import com.hms.util.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<Object> login(@RequestBody Map<String, String> loginRequest) {
        String staffcode = loginRequest.get("staffcode");
        String password = loginRequest.get("password");

        if (staffcode == null || password == null) {
            return ResponseEntity.badRequest().body("Staffcode and password are required");
        }

        User user = userRepository.findByStaffcode(staffcode);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return ResponseEntity.status(401).body("Invalid staffcode or password");
        }

        String token = jwtUtil.generateToken(staffcode, user.getRole());
        return ResponseEntity.ok(Map.of("token", token));
    }

    @PostMapping("/register")
    public ResponseEntity<Object> register(@RequestBody Map<String, String> registerRequest) {
        String staffcode = registerRequest.get("staffcode");
        String password = registerRequest.get("password");
        String role = registerRequest.get("role");

        if (staffcode == null || password == null || role == null) {
            return ResponseEntity.badRequest().body("Staffcode, role, and password are required");
        }

        if (!role.equals("OWNER") && !role.equals("MANAGER") && !role.equals("RECEPTIONIST")) {
            return ResponseEntity.badRequest().body("Invalid role");
        }

        if (userRepository.findByStaffcode(staffcode) != null) {
            return ResponseEntity.badRequest().body("Staffcode already exists");
        }

        User user = new User();
        user.setStaffcode(staffcode);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully");
    }
}
