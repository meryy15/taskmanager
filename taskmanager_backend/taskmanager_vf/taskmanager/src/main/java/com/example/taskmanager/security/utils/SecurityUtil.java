package com.example.taskmanager.security.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.core.task.VirtualThreadTaskExecutor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;

import java.security.SecureRandom;
import java.util.concurrent.CompletableFuture;

import org.springframework.stereotype.Component;

public class SecurityUtil {

    public static String getAuthenticatedUser() {
        // Retrieve the authentication object from the security context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // Check if the authentication object is not null and the principal is an instance of User
        if (authentication instanceof UsernamePasswordAuthenticationToken) {
            // Return the authenticated user
            return (String) authentication.getPrincipal();
        } else if (authentication.getPrincipal() instanceof User) {
            return ((User) authentication.getPrincipal()).getUsername();
        } else {
            // Throw a RuntimeException if the authenticated user is not found
            throw new RuntimeException("User not found in the security context");
        }
    }


    public static String generatePassword() {
        SecureRandom random = new SecureRandom();
        int length = random.nextInt(5) + 8; // generates a random number between 8 and 12
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@!#$%^&*()_+-=<>?/{}[]|";

        StringBuilder password = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int index = random.nextInt(characters.length());
            password.append(characters.charAt(index));
        }
        return password.toString();
    }
}
