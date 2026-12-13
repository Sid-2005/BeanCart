package com.beancart.authservice.controller;


import com.beancart.authservice.constants.Role;
import com.beancart.authservice.dto.LoginRequest;
import com.beancart.authservice.dto.RegisterRequest;
import com.beancart.authservice.dto.UpdateEmailRequest;
import com.beancart.authservice.dto.UpdatePasswordRequest;
import com.beancart.authservice.dto.UpdatePhoneRequest;
import com.beancart.authservice.dto.UpdateUsernameRequest;
import com.beancart.authservice.exception.DataEmptyOrNull;
import com.beancart.authservice.model.MyUser;
import com.beancart.authservice.model.MyUserDetails;
import com.beancart.authservice.service.JwtService;
import com.beancart.authservice.service.MyUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/auth")
public class AuthController {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private MyUserService service;

    @Autowired
    private AuthenticationManager authenticationManager;

    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);


    @PostMapping("login")
    public ResponseEntity<String> loginUser(@RequestBody LoginRequest request) {
        return authenticate(request, false);
    }

    @PostMapping("adminLogin")
    public ResponseEntity<String> loginAdmin(@RequestBody LoginRequest request) {
        return authenticate(request, true);
    }

    private ResponseEntity<String> authenticate(LoginRequest request, boolean adminOnly) {

        if (request == null
                || isBlank(request.getEmail())
                || isBlank(request.getPasswordHash())
           ) {
            throw new DataEmptyOrNull("Data is empty or Null");
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPasswordHash()
                    )
            );

            if (authentication.isAuthenticated() && authentication.getPrincipal() instanceof MyUserDetails principal) {
                Role userRole = principal.getUser().getRole();
                if (adminOnly && userRole != Role.ADMIN) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied: Admins only");
                }
                return new ResponseEntity<>(jwtService.generateToken(request.getEmail(), userRole), HttpStatus.OK);
            }
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
    }

    @PostMapping("register")
    public ResponseEntity<String> registerUser(@RequestBody RegisterRequest request) {
        if (request == null
                || isBlank(request.getUsername())
                || isBlank(request.getEmail())
                || isBlank(request.getPasswordHash())
                || isBlank(request.getPhone())) {
            throw new DataEmptyOrNull("Data is empty or Null");
        }

        request.setPasswordHash(encoder.encode(request.getPasswordHash()));
        MyUser user = new MyUser(request);
        service.register(user);
        return new ResponseEntity<>("User Registered", HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PutMapping("updateUsername")
    public ResponseEntity<String> updateUsername(@RequestBody UpdateUsernameRequest request, Authentication authentication) {
        if (request == null || isBlank(request.getUsername())) {
            throw new DataEmptyOrNull("Data is empty or Null");
        }
        service.updateUsername(authentication.getName(), request.getUsername());
        return ResponseEntity.ok("Username updated successfully");
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PutMapping("updatePassword")
    public ResponseEntity<String> updatePassword(@RequestBody UpdatePasswordRequest request, Authentication authentication) {
        if (request == null || isBlank(request.getCurrentPassword()) || isBlank(request.getNewPassword())) {
            throw new DataEmptyOrNull("Data is empty or Null");
        }
        service.updatePassword(authentication.getName(), request.getCurrentPassword(), request.getNewPassword(), encoder);
        return ResponseEntity.ok("Password updated successfully");
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PutMapping("updateEmail")
    public ResponseEntity<String> updateEmail(@RequestBody UpdateEmailRequest request, Authentication authentication) {
        if (request == null || isBlank(request.getEmail())) {
            throw new DataEmptyOrNull("Data is empty or Null");
        }
        service.updateEmail(authentication.getName(), request.getEmail());
        return ResponseEntity.ok("Email updated successfully");
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PutMapping("updatePhone")
    public ResponseEntity<String> updatePhone(@RequestBody UpdatePhoneRequest request, Authentication authentication) {
        if (request == null || isBlank(request.getPhone())) {
            throw new DataEmptyOrNull("Data is empty or Null");
        }
        service.updatePhone(authentication.getName(), request.getPhone());
        return ResponseEntity.ok("Phone updated successfully");
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }


}
