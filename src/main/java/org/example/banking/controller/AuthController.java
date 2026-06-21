package org.example.banking.controller;

import org.example.banking.Util.Jwtutil;
import org.example.banking.entity.User;
import org.example.banking.repository.Useraccount;
import org.example.banking.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private Useraccount useraccount;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private Jwtutil jwtutil;

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(
            @RequestBody Map<String, String> body) {

        String email = body.get("email");
        String password = body.get("password");

        if (useraccount.findByEmail(email).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Email already registered");
        }

        String encodedPassword = passwordEncoder.encode(password);

        User user = User.builder()
                .email(email)
                .password(encodedPassword)
                .build();

        userService.saveUser(user);

        return ResponseEntity.ok("Account Created Successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<?> userLogin(
            @RequestBody Map<String, String> body) {

        String email = body.get("email");
        String password = body.get("password");

        var userOptional = useraccount.findByEmail(email);

        if (userOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found");
        }

        User user = userOptional.get();

        if (!passwordEncoder.matches(password, user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid Password");
        }

        String token = jwtutil.Generatetoken(email);

        return ResponseEntity.ok(
                Map.of("token", token)
        );
    }
}