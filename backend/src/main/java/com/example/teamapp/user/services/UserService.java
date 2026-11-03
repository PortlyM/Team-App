package com.example.teamapp.user.services;

import com.example.teamapp.user.domain.dtos.RegisterUserRequest;
import com.example.teamapp.user.domain.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UserService {
    User registerUser(RegisterUserRequest registerUserRequest);
    Page<User> getAllUsers(Pageable pageable);
    long getTotalNumberOfUsers();
    User getUser(UUID userId);
    User getUserByEmail(String email);
    void deleteUser(UUID userId);
}
