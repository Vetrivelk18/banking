package org.example.banking.service;

import org.example.banking.entity.User;
import org.example.banking.repository.Useraccount;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private Useraccount useraccount;

    public User saveUser(User user) {
        return useraccount.save(user);
    }

    public User getUserById(Long id) {
        return useraccount.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}