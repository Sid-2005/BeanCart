package com.beancart.authservice.service;

import com.beancart.authservice.model.MyUser;
import com.beancart.authservice.repo.MyUserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MyUserService {

    @Autowired
    private MyUserRepo repo;


    public MyUser addUser(MyUser user) {
        return repo.save(user);
    }
}
