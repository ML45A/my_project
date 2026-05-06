package com.movieticket.controller;

import com.movieticket.entity.LoginRequest;
import com.movieticket.entity.RegisterRequest;
import com.movieticket.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest request) {
        return userService.login(request.getUsername(), request.getPassword());
    }
    
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody RegisterRequest request) {
        return userService.register(request.getUsername(), request.getPassword(), request.getRole(), request.getCinemaId());
    }
}
