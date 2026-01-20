package com.example.taskmanager.security.service.facade;


import com.example.taskmanager.security.dto.JWTAuthResponse;
import com.example.taskmanager.security.dto.LoginDto;
import com.example.taskmanager.security.dto.RegisterDto;

public interface AuthService {
    JWTAuthResponse login(LoginDto loginDto);

    String register(RegisterDto registerDto);
}
