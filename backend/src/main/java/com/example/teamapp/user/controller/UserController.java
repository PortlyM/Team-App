package com.example.teamapp.user.controller;

import com.example.teamapp.user.domain.UserMapper;
import com.example.teamapp.user.domain.dtos.RegisterUserRequest;
import com.example.teamapp.user.domain.dtos.UserDto;
import com.example.teamapp.user.domain.entity.User;
import com.example.teamapp.user.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(path = "api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @PostMapping(path = "/register")
    public ResponseEntity<UserDto> registerUser(@Valid @RequestBody RegisterUserRequest registerUserRequest) {
        UserDto createdUser = userService.registerUser(registerUserRequest);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<UserDto>> getAllUsers(Pageable pageable) {
        Page<UserDto> listOfUsers = userService.getAllUsers(pageable);
        return new ResponseEntity<>(listOfUsers, HttpStatus.OK);
    }

    @GetMapping(path = "/total")
    public ResponseEntity<Long> getTotalNumberOfUsers() {
        long totalNumberOfUsers = userService.getTotalNumberOfUsers();
        return new ResponseEntity<>(totalNumberOfUsers, HttpStatus.OK);
    }

    @GetMapping(path = "/{userid}")
    public ResponseEntity<UserDto> getUser(@PathVariable UUID userid) {
        UserDto user = userService.getUser(userid);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @DeleteMapping(path = "/{userid}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID userid) {
        userService.deleteUser(userid);
        return ResponseEntity.noContent().build();
    }
}
