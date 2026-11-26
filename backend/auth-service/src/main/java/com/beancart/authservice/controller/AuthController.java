package com.beancart.authservice.controller;

import com.beancart.authservice.dto.LoginRequest;
import com.beancart.authservice.model.MyUser;
import com.beancart.authservice.service.MyUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/auth")
public class AuthController {


    @Autowired
    private MyUserService service;

    @Autowired
    private AuthenticationManager authenticationManager;

    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);


    @PostMapping("login")
    public ResponseEntity<String> login(@RequestBody LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPasswordHash()
                )
        );

        if (authentication.isAuthenticated()) {
            return new ResponseEntity<>("Login successful", HttpStatus.OK);
        }
        return ResponseEntity.status(401).body("Invalid credentials");
    }

    @PostMapping("register")
    public MyUser registerUser(@RequestBody MyUser user) {
        user.setPasswordHash(encoder.encode(user.getPasswordHash()));
        return service.addUser(user);
    }


}
