package org.example.banking.controller;

import jakarta.validation.Valid;
import org.example.banking.Util.Jwtutil;
import org.example.banking.dto.LoginRequest;
import org.example.banking.dto.RegisterRequest;
import org.example.banking.entity.User;
import org.example.banking.exception.ApiException;
import org.example.banking.repository.Useraccount;
import org.example.banking.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final Useraccount useraccount;
    private final PasswordEncoder passwordEncoder;
    private final Jwtutil jwtutil;

    public AuthController(UserService userService, Useraccount useraccount,
                          PasswordEncoder passwordEncoder, Jwtutil jwtutil) {
        this.userService = userService;
        this.useraccount = useraccount;
        this.passwordEncoder = passwordEncoder;
        this.jwtutil = jwtutil;
    }

    @PostMapping("/register")
    public Map<String, String> registerUser(@Valid @RequestBody RegisterRequest request) {
        if (useraccount.findByEmail(request.email()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        }
        userService.saveUser(User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .build());
        return Map.of("message", "Account Created Successfully");
    }

    @PostMapping("/login")
    public Map<String, String> userLogin(@Valid @RequestBody LoginRequest request) {
        // Same answer for unknown email and wrong password, so it doesn't reveal who is registered.
        User user = useraccount.findByEmail(request.email())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return Map.of("token", jwtutil.Generatetoken(user.getEmail()));
    }
}
