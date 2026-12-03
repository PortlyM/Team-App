package com.example.teamapp.user.services;

import com.example.teamapp.user.domain.dtos.RegisterUserRequest;
import com.example.teamapp.user.domain.dtos.UserDto;
import com.example.teamapp.user.domain.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UserService {
    UserDto registerUser(RegisterUserRequest registerUserRequest);
    Page<UserDto> getAllUsers(Pageable pageable);
    long getTotalNumberOfUsers();
    UserDto getUser(UUID userId);
    User getUserByEmail(String email);
    void deleteUser(UUID userId);
}
