package com.beancart.authservice.service;

import com.beancart.authservice.exception.EmailExists;
import com.beancart.authservice.model.MyUser;
import com.beancart.authservice.repo.MyUserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class MyUserService {

    @Autowired
    private MyUserRepo repo;


    public MyUser addUser(MyUser user) {
        return repo.save(user);
    }

    public void register(MyUser user) {

        if(repo.existsByEmail(user.getEmail()) )
            throw new EmailExists("Email Already Exist");
        else
            repo.save(user);
    }

    public void updateUsername(String currentEmail, String newUsername) {
        MyUser user = findUserByEmail(currentEmail);
        user.setUsername(newUsername);
        repo.save(user);
    }

    public void updatePassword(String currentEmail, String currentPassword, String newPassword, BCryptPasswordEncoder encoder) {
        MyUser user = findUserByEmail(currentEmail);
        if (!encoder.matches(currentPassword, user.getPasswordHash())) {
            throw new BadCredentialsException("Current password is incorrect");
        }
        user.setPasswordHash(encoder.encode(newPassword));
        repo.save(user);
    }

    public void updateEmail(String currentEmail, String newEmail) {
        if (repo.existsByEmail(newEmail)) {
            throw new EmailExists("Email Already Exist");
        }
        MyUser user = findUserByEmail(currentEmail);
        user.setEmail(newEmail);
        repo.save(user);
    }

    public void updatePhone(String currentEmail, String newPhone) {
        MyUser user = findUserByEmail(currentEmail);
        user.setPhone(newPhone);
        repo.save(user);
    }

    private MyUser findUserByEmail(String email) {
        return repo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }
}
