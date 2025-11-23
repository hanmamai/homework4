package com.example;

import com.example.entity.User;
import com.example.service.UserService;
import com.example.util.HibernateUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Logger logger = LogManager.getLogger(Main.class);
    private static final UserService userService = new UserService();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        logger.info("Запуск приложения");

        try {
            displayMenu();
            boolean running = true;

            while (running) {
                System.out.print("\nВыберите действие: ");
                String choice = scanner.nextLine();

                switch (choice) {
                    case "1":
                        createUser();
                        break;
                    case "2":
                        getUserById();
                        break;
                    case "3":
                        getAllUsers();
                        break;
                    case "4":
                        updateUser();
                        break;
                    case "5":
                        deleteUser();
                        break;
                    case "6":
                        findUsersByName();
                        break;
                    case "7":
                        findUserByEmail();
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Неправильное действие. Пожалуйста повторите.");
                }

                if (running) {
                    System.out.println("\nНажмите Enter для продолжения");
                    scanner.nextLine();
                    displayMenu();
                }
            }

        } catch (Exception e) {
            logger.error("Application error", e);
            System.out.println("Ошибка: " + e.getMessage());
        } finally {
            scanner.close();
            HibernateUtil.shutdown();
            logger.info("User Service приложение остановлено");
        }
    }

    private static void displayMenu() {
        System.out.println("\n== User Service ==");
        System.out.println("1. Создать пользователя");
        System.out.println("2. Получить пользователя по ID");
        System.out.println("3. Получить всех пользователей");
        System.out.println("4. Обновить пользователя");
        System.out.println("5. Удалить пользователя");
        System.out.println("6. Поиск пользователей по имени");
        System.out.println("7. Поиск пользователей по Email");
        System.out.println("0. Выход");
    }

    private static void createUser() {
        try {
            System.out.println("\n-- Создать пользователя --");
            System.out.print("Введите имя: ");
            String name = scanner.nextLine();

            System.out.print("Введите email: ");
            String email = scanner.nextLine();

            System.out.print("Введите возраст: ");
            int age = Integer.parseInt(scanner.nextLine());

            User user = userService.createUser(name, email, age);
            System.out.println("Пользователь создан: " + user);

        } catch (NumberFormatException e) {
            System.out.println("Неверный формат возраста. Пожалуйста, введите число.");
        } catch (Exception e) {
            System.out.println("Ошибка при создании пользователя: " + e.getMessage());
        }
    }

    private static void getUserById() {
        try {
            System.out.println("\n-- Получить пользователя по ID --");
            System.out.print("Введите  ID пользователя: ");
            Long id = Long.parseLong(scanner.nextLine());

            Optional<User> user = userService.getUserById(id);
            if (user.isPresent()) {
                System.out.println("Пользователь найден: " + user.get());
            } else {
                System.out.println("Пользователь не найден: " + id);
            }

        } catch (NumberFormatException e) {
            System.out.println("Неверный формат ID. Пожалуйста, введите число.");
        }
    }

    private static void getAllUsers() {
        System.out.println("\n-- Все пользователи --");
        List<User> users = userService.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("Пользователи не найдены.");
        } else {
            users.forEach(System.out::println);
        }
    }

    private static void updateUser() {
        try {
            System.out.println("\n-- Обновить пользователя --");
            System.out.print("Введите ID пользователя для обновления: ");
            Long id = Long.parseLong(scanner.nextLine());

            System.out.print("Введите новое имя (нажмите Enter, чтобы пропустить): ");
            String name = scanner.nextLine();
            name = name.isEmpty() ? null : name;

            System.out.print("Введите новый email  (нажмите Enter, чтобы пропустить): ");
            String email = scanner.nextLine();
            email = email.isEmpty() ? null : email;

            System.out.print("Введите новый возраст (нажмите Enter, чтобы пропустить): ");
            String ageInput = scanner.nextLine();
            Integer age = ageInput.isEmpty() ? null : Integer.parseInt(ageInput);

            User updatedUser = userService.updateUser(id, name, email, age);
            System.out.println("Пользователь успешно обновился: " + updatedUser);

        } catch (NumberFormatException e) {
            System.out.println("Недопустимый формат чисел.");
        } catch (Exception e) {
            System.out.println("Ошибка при обновлении пользователя: " + e.getMessage());
        }
    }

    private static void deleteUser() {
        try {
            System.out.println("\n-- Удаление пользователя --");
            System.out.print("ВВедите ID для удаления: ");
            Long id = Long.parseLong(scanner.nextLine());

            userService.deleteUser(id);
            System.out.println("Пользователь успешно удален");

        } catch (NumberFormatException e) {
            System.out.println("Неверный формат ID. Пожалуйста, введите номер.");
        } catch (Exception e) {
            System.out.println("Ошибка при удалении пользователя: " + e.getMessage());
        }
    }

    private static void findUsersByName() {
        System.out.println("\n-- Поиск пользователей по имени --");
        System.out.print("Введите имя для поиска: ");
        String name = scanner.nextLine();

        List<User> users = userService.findUsersByName(name);

        if (users.isEmpty()) {
            System.out.println("Не найдено пользователей с таким именем: " + name);
        } else {
            users.forEach(System.out::println);
        }
    }

    private static void findUserByEmail() {
        System.out.println("\n-- Поиск пользователя по Email --");
        System.out.print("ВВедите email для поиска: ");
        String email = scanner.nextLine();

        Optional<User> user = userService.findUserByEmail(email);

        if (user.isPresent()) {
            System.out.println("Пользователь найден: " + user.get());
        } else {
            System.out.println("Пользователь не найден по email: " + email);
        }
    }
}