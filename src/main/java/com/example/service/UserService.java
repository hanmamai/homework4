package com.example.service;

import com.example.dao.UserDao;
import com.example.dao.UserDaoImpl;
import com.example.entity.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Optional;

public class UserService {

    private static final Logger logger = LogManager.getLogger(UserService.class);
    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public UserService() {
        this.userDao = new UserDaoImpl();
    }

    public User createUser(String name, String email, Integer age) {
        logger.info("Creating new user: {}, {}, {}", name, email, age);

        // Проверка уникальности email
        Optional<User> existingUser = userDao.findByEmail(email);
        if (existingUser.isPresent()) {
            throw new IllegalArgumentException("User with email " + email + " already exists");
        }

        User user = new User(name, email, age);
        return userDao.save(user);
    }

    public Optional<User> getUserById(Long id) {
        logger.info("Retrieving user by id: {}", id);
        return userDao.findById(id);
    }

    public List<User> getAllUsers() {
        logger.info("Retrieving all users");
        return userDao.findAll();
    }

    public User updateUser(Long id, String name, String email, Integer age) {
        logger.info("Updating user with id: {}", id);

        User user = userDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User with id " + id + " not found"));

        // Проверка уникальности email для других пользователей
        if (email != null && !email.equals(user.getEmail())) {
            Optional<User> existingUser = userDao.findByEmail(email);
            if (existingUser.isPresent() && !existingUser.get().getId().equals(id)) {
                throw new IllegalArgumentException("User with email " + email + " already exists");
            }
        }

        if (name != null) user.setName(name);
        if (email != null) user.setEmail(email);
        if (age != null) user.setAge(age);

        return userDao.update(user);
    }

    public void deleteUser(Long id) {
        logger.info("Deleting user with id: {}", id);
        userDao.delete(id);
    }

    public List<User> findUsersByName(String name) {
        logger.info("Searching users by name: {}", name);
        return userDao.findByName(name);
    }

    public Optional<User> findUserByEmail(String email) {
        logger.info("Searching user by email: {}", email);
        return userDao.findByEmail(email);
    }
}