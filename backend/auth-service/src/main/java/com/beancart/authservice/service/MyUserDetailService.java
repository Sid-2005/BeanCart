package com.beancart.authservice.service;

import com.beancart.authservice.model.MyUser;
import com.beancart.authservice.model.MyUserDetails;
import com.beancart.authservice.repo.MyUserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MyUserDetailService implements UserDetailsService {

    @Autowired
    private MyUserRepo repo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        MyUser user = repo.findByEmail(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Username not found: " + username
                        )
                );
        return new MyUserDetails(user);
    }
}
