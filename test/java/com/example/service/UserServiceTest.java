package com.example.service;

import com.example.dao.UserDao;
import com.example.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserDao userDao;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userDao);
    }

    @Test
    void createUser_ShouldCreateUser_WhenEmailIsUnique() {
        // Arrange
        String name = "John Doe";
        String email = "john@example.com";
        int age = 30;

        when(userDao.findByEmail(email)).thenReturn(Optional.empty());
        when(userDao.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        // Act
        User result = userService.createUser(name, email, age);

        // Assert
        assertNotNull(result);
        assertEquals(name, result.getName());
        assertEquals(email, result.getEmail());
        assertEquals(age, result.getAge());

        verify(userDao).findByEmail(email);
        verify(userDao).save(any(User.class));
    }

    @Test
    void createUser_ShouldThrowException_WhenEmailExists() {
        // Arrange
        String name = "John Doe";
        String email = "john@example.com";
        int age = 30;

        User existingUser = new User("Existing User", email, 25);
        when(userDao.findByEmail(email)).thenReturn(Optional.of(existingUser));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(name, email, age)
        );

        assertEquals("User with email " + email + " already exists", exception.getMessage());
        verify(userDao).findByEmail(email);
        verify(userDao, never()).save(any(User.class));
    }

    @Test
    void getUserById_ShouldReturnUser_WhenUserExists() {
        // Arrange
        Long userId = 1L;
        User expectedUser = new User("John Doe", "john@example.com", 30);
        expectedUser.setId(userId);

        when(userDao.findById(userId)).thenReturn(Optional.of(expectedUser));

        // Act
        Optional<User> result = userService.getUserById(userId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(expectedUser, result.get());
        verify(userDao).findById(userId);
    }

    @Test
    void getUserById_ShouldReturnEmpty_WhenUserNotExists() {
        // Arrange
        Long userId = 999L;
        when(userDao.findById(userId)).thenReturn(Optional.empty());

        // Act
        Optional<User> result = userService.getUserById(userId);

        // Assert
        assertTrue(result.isEmpty());
        verify(userDao).findById(userId);
    }

    @Test
    void getAllUsers_ShouldReturnAllUsers() {
        // Arrange
        List<User> expectedUsers = Arrays.asList(
                new User("John Doe", "john@example.com", 30),
                new User("Jane Smith", "jane@example.com", 25)
        );

        when(userDao.findAll()).thenReturn(expectedUsers);

        // Act
        List<User> result = userService.getAllUsers();

        // Assert
        assertEquals(2, result.size());
        assertEquals(expectedUsers, result);
        verify(userDao).findAll();
    }

    @Test
    void updateUser_ShouldUpdateUser_WhenUserExistsAndEmailIsUnique() {
        // Arrange
        Long userId = 1L;
        User existingUser = new User("Old Name", "old@example.com", 25);
        existingUser.setId(userId);

        when(userDao.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userDao.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(userDao.update(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User result = userService.updateUser(userId, "New Name", "new@example.com", 30);

        // Assert
        assertEquals("New Name", result.getName());
        assertEquals("new@example.com", result.getEmail());
        assertEquals(30, result.getAge());

        verify(userDao).findById(userId);
        verify(userDao).findByEmail("new@example.com");
        verify(userDao).update(existingUser);
    }

    @Test
    void updateUser_ShouldThrowException_WhenUserNotExists() {
        // Arrange
        Long userId = 999L;
        when(userDao.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateUser(userId, "New Name", "new@example.com", 30)
        );

        assertEquals("User with id " + userId + " not found", exception.getMessage());
        verify(userDao).findById(userId);
        verify(userDao, never()).update(any(User.class));
    }

    @Test
    void updateUser_ShouldThrowException_WhenEmailTakenByOtherUser() {
        // Arrange
        Long userId = 1L;
        User existingUser = new User("John Doe", "john@example.com", 30);
        existingUser.setId(userId);

        User otherUser = new User("Other User", "other@example.com", 25);
        otherUser.setId(2L);

        when(userDao.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userDao.findByEmail("other@example.com")).thenReturn(Optional.of(otherUser));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateUser(userId, "John Doe", "other@example.com", 30)
        );

        assertEquals("User with email other@example.com already exists", exception.getMessage());
    }

    @Test
    void deleteUser_ShouldDeleteUser() {
        // Arrange
        Long userId = 1L;

        // Act
        userService.deleteUser(userId);

        // Assert
        verify(userDao).delete(userId);
    }

    @Test
    void findUsersByName_ShouldReturnMatchingUsers() {
        // Arrange
        String searchName = "John";
        List<User> expectedUsers = Arrays.asList(
                new User("John Doe", "john1@example.com", 30),
                new User("John Smith", "john2@example.com", 25)
        );

        when(userDao.findByName(searchName)).thenReturn(expectedUsers);

        // Act
        List<User> result = userService.findUsersByName(searchName);

        // Assert
        assertEquals(2, result.size());
        verify(userDao).findByName(searchName);
    }

    @Test
    void findUserByEmail_ShouldReturnUser_WhenEmailExists() {
        // Arrange
        String email = "john@example.com";
        User expectedUser = new User("John Doe", email, 30);

        when(userDao.findByEmail(email)).thenReturn(Optional.of(expectedUser));

        // Act
        Optional<User> result = userService.findUserByEmail(email);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(expectedUser, result.get());
        verify(userDao).findByEmail(email);
    }
}