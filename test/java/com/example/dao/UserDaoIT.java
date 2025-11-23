package com.example.dao;

import com.example.entity.User;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.example.testutil.BaseIntegrationTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserDaoIT extends BaseIntegrationTest {

    private UserDao userDao;

    @BeforeEach
    void setUp() {
        userDao = new UserDaoImpl(sessionFactory);
        clearDatabase();
    }

    private void clearDatabase() {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.createMutationQuery("DELETE FROM User").executeUpdate();
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
        }
    }

    @Test
    void save_ShouldPersistUser() {
        // Arrange
        User user = new User("John Doe", "john@example.com", 30);

        // Act
        User savedUser = userDao.save(user);

        // Assert
        assertNotNull(savedUser.getId());
        assertEquals("John Doe", savedUser.getName());
        assertEquals("john@example.com", savedUser.getEmail());
        assertEquals(30, savedUser.getAge());
        assertNotNull(savedUser.getCreatedAt());
    }

    @Test
    void findById_ShouldReturnUser_WhenUserExists() {
        // Arrange
        User user = new User("John Doe", "john@example.com", 30);
        User savedUser = userDao.save(user);

        // Act
        Optional<User> foundUser = userDao.findById(savedUser.getId());

        // Assert
        assertTrue(foundUser.isPresent());
        assertEquals(savedUser.getId(), foundUser.get().getId());
        assertEquals("John Doe", foundUser.get().getName());
    }

    @Test
    void findById_ShouldReturnEmpty_WhenUserNotExists() {
        // Act
        Optional<User> foundUser = userDao.findById(999L);

        // Assert
        assertTrue(foundUser.isEmpty());
    }

    @Test
    void findAll_ShouldReturnAllUsers() {
        // Arrange
        userDao.save(new User("John Doe", "john@example.com", 30));
        userDao.save(new User("Jane Smith", "jane@example.com", 25));

        // Act
        List<User> users = userDao.findAll();

        // Assert
        assertEquals(2, users.size());
    }

    @Test
    void update_ShouldUpdateUser() {
        // Arrange
        User user = new User("John Doe", "john@example.com", 30);
        User savedUser = userDao.save(user);

        savedUser.setName("John Updated");
        savedUser.setEmail("john.updated@example.com");
        savedUser.setAge(35);

        // Act
        User updatedUser = userDao.update(savedUser);

        // Assert
        assertEquals("John Updated", updatedUser.getName());
        assertEquals("john.updated@example.com", updatedUser.getEmail());
        assertEquals(35, updatedUser.getAge());
    }

    @Test
    void delete_ShouldRemoveUser() {
        // Arrange
        User user = new User("John Doe", "john@example.com", 30);
        User savedUser = userDao.save(user);

        // Act
        userDao.delete(savedUser.getId());

        // Assert
        Optional<User> foundUser = userDao.findById(savedUser.getId());
        assertTrue(foundUser.isEmpty());
    }

    @Test
    void findByEmail_ShouldReturnUser_WhenEmailExists() {
        // Arrange
        User user = new User("John Doe", "john@example.com", 30);
        userDao.save(user);

        // Act
        Optional<User> foundUser = userDao.findByEmail("john@example.com");

        // Assert
        assertTrue(foundUser.isPresent());
        assertEquals("john@example.com", foundUser.get().getEmail());
    }

    @Test
    void findByEmail_ShouldReturnEmpty_WhenEmailNotExists() {
        // Act
        Optional<User> foundUser = userDao.findByEmail("nonexistent@example.com");

        // Assert
        assertTrue(foundUser.isEmpty());
    }

    @Test
    void findByName_ShouldReturnUsers_WhenNameMatches() {
        // Arrange
        userDao.save(new User("John Doe", "john1@example.com", 30));
        userDao.save(new User("John Smith", "john2@example.com", 25));
        userDao.save(new User("Jane Doe", "jane@example.com", 28));

        // Act
        List<User> users = userDao.findByName("John");

        // Assert
        assertEquals(2, users.size());
        assertTrue(users.stream().allMatch(u -> u.getName().contains("John")));
    }
}