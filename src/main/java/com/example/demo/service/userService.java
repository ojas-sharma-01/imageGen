package com.example.demo.service;

import com.example.demo.entity.userEntity;
import com.example.demo.repository.userRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class userService {

    private static final Logger log = LoggerFactory.getLogger(userService.class);

    @Autowired
    private userRepository userRepo;

    public void saveUser (userEntity user) {

        userRepo.save(user);
    }

    public java.util.List<userEntity> getUsers () {
        return userRepo.findAll();
    }

    public Boolean deleteUser(String userID) {
        userRepo.deleteById(userID);
        return true;
    }
}

// wallet -> card (one to many)
// card -> card transactions

// wallet
// wallet id        