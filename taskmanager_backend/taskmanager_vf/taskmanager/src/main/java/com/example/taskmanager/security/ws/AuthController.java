package com.example.taskmanager.security.ws;

import com.example.taskmanager.security.dto.JWTAuthResponse;
import com.example.taskmanager.security.dto.LoginDto;
import com.example.taskmanager.security.dto.RegisterDto;
import com.example.taskmanager.security.service.facade.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public JWTAuthResponse login(@RequestBody LoginDto loginDto) {
        return authService.login(loginDto);
    }

    @PostMapping("/register")
    public String register(@RequestBody RegisterDto registerDto) {
        return authService.register(registerDto);
    }
}
