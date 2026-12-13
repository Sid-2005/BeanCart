package com.beancart.authservice.model;

import com.beancart.authservice.constants.Role;
import com.beancart.authservice.dto.RegisterRequest;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MyUser {

    public MyUser(RegisterRequest request)
    {
        this.username = request.getUsername();
        this.email = request.getEmail();
        this.passwordHash = request.getPasswordHash();
        this.phone = request.getPhone();
        this.role = Role.USER;
        this.createdAt = LocalDateTime.now();
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    private String passwordHash;

    private String phone;

    @Enumerated(EnumType.STRING)
    private Role role;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

