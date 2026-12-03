package com.example.teamapp.user.services.impl;

import com.example.teamapp.user.domain.UserMapper;
import com.example.teamapp.user.domain.dtos.RegisterUserRequest;
import com.example.teamapp.user.domain.dtos.UserDto;
import com.example.teamapp.user.domain.entity.User;
import com.example.teamapp.user.repository.UserRepository;
import com.example.teamapp.user.services.UserService;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public UserDto registerUser(RegisterUserRequest registerUserRequest) {
        User requestedRegister = userMapper.toEntity(registerUserRequest);
        requestedRegister.setPassword(passwordEncoder.encode(registerUserRequest.getPassword()));
        if (!userRepository.existsByEmail(registerUserRequest.getEmail())) {
            User savedUser = userRepository.save(requestedRegister);
            return userMapper.toDto(savedUser);
        }
        throw new EntityExistsException("User with email " + registerUserRequest.getEmail() + " already exists");
    }

    @Override
    public Page<UserDto> getAllUsers(Pageable pageable) {
        return userMapper.toDto(userRepository.findAll(pageable));
    }

    @Override
    public long getTotalNumberOfUsers() {
        return userRepository.count();
    }

    @Override
    public UserDto getUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User with id " + userId + " does not exist"));
        return userMapper.toDto(user);
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User with email " + email + " does not exist"));
    }

    @Override
    public void deleteUser(UUID userId) {
        userRepository.deleteById(userId);
    }
}
