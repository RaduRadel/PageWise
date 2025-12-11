package com.pagewise.user.service;

import com.pagewise.user.model.User;
import com.pagewise.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("USER001", "Test User", "test@example.com", User.UserType.READER);
    }

    @Test
    void getAllUsers_ShouldReturnAllUsers() {
        List<User> users = Arrays.asList(testUser, new User());
        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertEquals(2, result.size());
        verify(userRepository).findAll();
    }

    @Test
    void getUserById_WhenUserExists_ShouldReturnUser() {
        when(userRepository.findById("USER001")).thenReturn(Optional.of(testUser));

        User result = userService.getUserById("USER001");

        assertNotNull(result);
        assertEquals("Test User", result.getName());
    }

    @Test
    void getUserById_WhenUserNotExists_ShouldReturnNull() {
        when(userRepository.findById("INVALID")).thenReturn(Optional.empty());

        User result = userService.getUserById("INVALID");

        assertNull(result);
    }

    @Test
    void createUser_ShouldSaveAndReturnUser() {
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = userService.createUser(testUser);

        assertNotNull(result);
        assertEquals("USER001", result.getId());
        verify(userRepository).save(testUser);
    }

    @Test
    void updateUser_WhenUserExists_ShouldUpdateAndReturn() {
        when(userRepository.existsById("USER001")).thenReturn(true);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = userService.updateUser(testUser);

        assertNotNull(result);
        verify(userRepository).save(testUser);
    }

    @Test
    void updateUser_WhenUserNotExists_ShouldReturnNull() {
        when(userRepository.existsById("USER001")).thenReturn(false);

        User result = userService.updateUser(testUser);

        assertNull(result);
        verify(userRepository, never()).save(any());
    }

    @Test
    void deleteUser_ShouldCallRepositoryDelete() {
        doNothing().when(userRepository).deleteById("USER001");

        userService.deleteUser("USER001");

        verify(userRepository).deleteById("USER001");
    }

    @Test
    void validateUser_WhenUserExistsAndActive_ShouldReturnTrue() {
        when(userRepository.findById("USER001")).thenReturn(Optional.of(testUser));

        boolean result = userService.validateUser("USER001");

        assertTrue(result);
    }

    @Test
    void validateUser_WhenUserNotExists_ShouldReturnFalse() {
        when(userRepository.findById("INVALID")).thenReturn(Optional.empty());

        boolean result = userService.validateUser("INVALID");

        assertFalse(result);
    }

    @Test
    void validateUser_WhenUserInactive_ShouldReturnFalse() {
        testUser.setActive(false);
        when(userRepository.findById("USER001")).thenReturn(Optional.of(testUser));

        boolean result = userService.validateUser("USER001");

        assertFalse(result);
    }

    @Test
    void getUserByEmail_WhenUserExists_ShouldReturnUser() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        User result = userService.getUserByEmail("test@example.com");

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
    }
}
