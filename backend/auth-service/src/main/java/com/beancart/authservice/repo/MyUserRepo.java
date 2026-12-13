package com.beancart.authservice.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import com.beancart.authservice.model.MyUser;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MyUserRepo extends JpaRepository<MyUser, Long> {

    Optional<MyUser> findByEmail(String username);

    boolean existsByEmail(String email);
}
