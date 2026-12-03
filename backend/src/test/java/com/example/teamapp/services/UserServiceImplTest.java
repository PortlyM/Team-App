package com.example.teamapp.services;

import com.example.teamapp.user.domain.UserMapper;
import com.example.teamapp.user.domain.dtos.RegisterUserRequest;
import com.example.teamapp.user.domain.dtos.UserDto;
import com.example.teamapp.user.domain.entity.User;
import com.example.teamapp.user.repository.UserRepository;
import com.example.teamapp.user.services.impl.UserServiceImpl;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.example.teamapp.util.TestDataUtil.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void testRegisterUser_ShouldReturnSavedUser_WhenNoUserExist() {
        RegisterUserRequest registerUserRequest = new RegisterUserRequest();
        registerUserRequest.setName("Tets User");
        registerUserRequest.setEmail("test@example.com");
        registerUserRequest.setPassword("testpassword");

        User mappedUser = createTestUser();
        UserDto mappedEntity = createTestUserDto();

        User savedUser = createTestUser("test@example.com", "Test User");
        savedUser.setPassword("encodedPassword");
        savedUser.setId(mappedEntity.getId() );

        when(userMapper.toEntity(registerUserRequest)).thenReturn(mappedUser);
        when(passwordEncoder.encode("testpassword")).thenReturn("encodedPassword");
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(userRepository.save(mappedUser)).thenReturn(savedUser);
        when(userMapper.toDto(savedUser)).thenReturn(mappedEntity);

        UserDto result = userService.registerUser(registerUserRequest);

        assertNotNull(result);
        assertEquals(result.getId(), savedUser.getId());
        assertEquals(result.getName(), savedUser.getName());

        verify(userRepository, times(1)).existsByEmail("test@example.com");
        verify(userRepository, times(1)).save(mappedUser);
    }

    @Test
    void testRegisterUser_ShouldThrowException_WhenUserWithGivenEmailExists() {
        RegisterUserRequest registerUserRequest = new RegisterUserRequest();
        registerUserRequest.setName("Tets User");
        registerUserRequest.setEmail("test@example.com");
        registerUserRequest.setPassword("testpassword");

        User mappedUser = createTestUser();
        UserDto mappedUserDto = createTestUserDto();
        mappedUserDto.setId(mappedUser.getId());

        when(userMapper.toEntity(registerUserRequest)).thenReturn(mappedUser);
        when(passwordEncoder.encode("testpassword")).thenReturn("encodedPassword");
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);
        when(userMapper.toDto(mappedUser)).thenReturn(mappedUserDto);

        EntityExistsException exception = assertThrows(
                EntityExistsException.class,
                () -> userService.registerUser(registerUserRequest)
        );

        assertEquals("User with email test@example.com already exists", exception.getMessage());
        verify(userRepository, never()).save(mappedUser);
    }

    @Test
    void getAllUsers_ShouldReturnListOfUsers() {
        User testUser1 = createTestUser();
        User testUser2 = createTestUser("test2@example.com", "testUser2");
        UserDto testUserDto1 = createTestUserDto();
        UserDto testUserDto2 = createTestUserDto("test2@example.com", "testUser2");

        Pageable pageable = createPageable();

        List<User> listOfUsers = List.of(testUser2, testUser1);
        Page<User> pageOfUsers = new PageImpl<>(listOfUsers, pageable, 2);
        List<UserDto> listOfUsersDto = List.of(testUserDto2, testUserDto1);
        Page<UserDto> expectedPageOfUsers = new PageImpl<>(listOfUsersDto, pageable, 2);

        when(userRepository.findAll(pageable)).thenReturn(pageOfUsers);
        when(userMapper.toDto(pageOfUsers)).thenReturn(expectedPageOfUsers);

        Page<UserDto> result = userService.getAllUsers(pageable);

        assertEquals(result.getTotalElements(), expectedPageOfUsers.getTotalElements());
        assertEquals(result.getContent(), expectedPageOfUsers.getContent());

        verify(userRepository, times(1)).findAll(pageable);
    }

    @Test
    void getUser_ShouldReturnUser_WhenUserExists() {
        User user = createTestUser();
        UserDto returnedUser = createTestUserDto();

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(returnedUser);

        UserDto result = userService.getUser(user.getId());

        assertEquals(result.getEmail(), returnedUser.getEmail());
        assertEquals(result.getName(), returnedUser.getName());

        verify(userRepository, times(1)).findById(user.getId());
    }

    @Test
    void getUser_ShouldThrowException_WhenUserNotExist() {
        UUID uuid = UUID.randomUUID();

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> userService.getUser(uuid)
        );

        assertEquals(exception.getMessage(), "User with id " + uuid + " does not exist");

        verify(userRepository, times(1)).findById(uuid);
    }
}
