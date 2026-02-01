package com.strelnikova.service;

import com.strelnikova.dao.UserDao;
import com.strelnikova.dao.UserDaoImpl;
import com.strelnikova.model.User;
import lombok.extern.slf4j.Slf4j;

import java.util.Scanner;
import java.util.UUID;

@Slf4j
public class ConsoleService {
    private final Scanner scanner;
    private final UserService userService;
    private final UserDao userDao;

    public ConsoleService() {
        this.userDao = new UserDaoImpl();
        this.userService = new UserService(userDao);
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = getIntInput("Select option: ");

            try {
                switch (choice) {
                    case 1 -> createUser();
                    case 2 -> findUserById();
                    case 3 -> listAllUsers();
                    case 4 -> updateUser();
                    case 5 -> deleteUser();
                    case 0 -> {
                        running = false;
                        System.out.println("Shutting down...");
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Validation error: " + e.getMessage());
                log.warn("Validation error: {}", e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
                log.error("Operation error: {}", e.getMessage());
            }

        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n    === User Service ===     ");
        System.out.println("┌─────────────────────────────┐");
        System.out.println("│         MAIN MENU           │");
        System.out.println("├─────────────────────────────┤");
        System.out.println("│ 1. Create new user          │");
        System.out.println("│ 2. Find user by ID          │");
        System.out.println("│ 3. List all users           │");
        System.out.println("│ 4. Update user              │");
        System.out.println("│ 5. Delete user              │");
        System.out.println("│ 0. Exit                     │");
        System.out.println("└─────────────────────────────┘");
    }

    private void createUser() {
        System.out.println("\n--- Create New User ---");
        String name = getStringInput("Enter name: ");
        String email = getStringInput("Enter email: ");
        Integer age = getIntegerInput("Enter age: ");

        User user = userService.createUser(name, email, age);
        System.out.printf("✓ User created successfully with ID: %s%n", user.getId());
    }

    private void findUserById() {
        System.out.println("\n--- Find User ---");
        UUID id = getUUIDInput("Enter user ID: ");

        userService.getUserById(id).ifPresentOrElse(
                user -> {
                    System.out.println("\nUser found:");
                    printUser(user);
                },
                () -> System.out.printf("✗ User not found with ID: %s%n", id)
        );
    }

    private void listAllUsers() {
        System.out.println("\n--- User List ---");
        var users = userService.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("No users found in database.");
        } else {
            System.out.printf("%-36s %-20s %-25s %-5s %-20s%n",
                    "ID", "Name", "Email", "Age", "Created At");
            System.out.println("--------------------------------------------------------------------------------");
            users.forEach(user -> printUser(user));
            System.out.printf("Total users: %d%n", users.size());
        }
    }

    private void updateUser() {
        System.out.println("\n--- Update User ---");
        UUID id = getUUIDInput("Enter user ID to update: ");

        userService.getUserById(id).orElseThrow(() ->
                new RuntimeException(String.format("User not found with ID: %s", id)));

        String name = getStringInput("Enter new name: ");
        String email = getStringInput("Enter new email: ");
        Integer age = getIntegerInput("Enter new age: ");

        User updatedUser = userService.updateUser(id, name, email, age);
        System.out.println("✓ User updated successfully");
        printUser(updatedUser);
    }

    private void deleteUser() {
        System.out.println("\n--- Delete User ---");
        UUID id = getUUIDInput("Enter user ID to delete: ");
        System.out.print("Are you sure? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("yes") || confirm.equals("y")) {
            userService.deleteUser(id);
            System.out.println("✓ User deleted successfully");
        } else {
            System.out.println("Operation cancelled");
        }
    }

    private void printUser(User user) {
        System.out.printf("%-36s %-20s %-25s %-5d %-20s%n",
                user.getId(),
                truncate(user.getName(), 20),
                truncate(user.getEmail(), 25),
                user.getAge(),
                user.getCreatedAt()
        );
    }

    private static String truncate(String str, int length) {
        return str.length() > length ? str.substring(0, length - 3) + "..." : str;
    }

    private String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private Integer getIntegerInput(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
            return getIntegerInput(prompt);
        }
    }


    private UUID getUUIDInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return UUID.fromString(scanner.nextLine().trim());
            } catch (IllegalArgumentException e) {
                System.out.println("Please enter a valid UUID (example: 550e8400-e29b-41d4-a716-446655440000).");
            }
        }
    }


}
