package com.strelnikova.service;

import com.strelnikova.dao.UserDao;
import com.strelnikova.model.User;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private UserService userService;

    private static final String TEST_NAME = "Ivan";
    private static final String TEST_EMAIL = "ivan@gmail.com";
    private static final int TEST_AGE = 25;

    @Nested
    @DisplayName("Create User Tests")
    class CreateUserTests {

        @Test
        @DisplayName("Should create user with valid data")
        void shouldCreateUserWithValidData() {

            when(userDao.existsByEmail(TEST_EMAIL)).thenReturn(false);
            when(userDao.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

            User result = userService.createUser(TEST_NAME, TEST_EMAIL, TEST_AGE);

            assertNotNull(result);
            assertEquals(TEST_NAME, result.getName());
            assertEquals(TEST_EMAIL, result.getEmail());
            assertEquals(TEST_AGE, result.getAge());

            ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
            verify(userDao).save(userCaptor.capture());

            User savedUser = userCaptor.getValue();
            assertEquals(TEST_NAME, savedUser.getName());
            assertEquals(TEST_EMAIL, savedUser.getEmail());
        }

        @Test
        @DisplayName("Should throw exception when email already exists")
        void shouldThrowWhenEmailExists() {
            when(userDao.existsByEmail(TEST_EMAIL)).thenReturn(true);

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.createUser(TEST_NAME, TEST_EMAIL, TEST_AGE)
            );

            assertEquals(String.format("Email already in use: %s", TEST_EMAIL), exception.getMessage());
            verify(userDao, never()).save(any());
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("Should throw exception when name is invalid")
        void shouldThrowWhenNameInvalid(String invalidName) {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.createUser(invalidName, TEST_EMAIL, TEST_AGE)
            );

            assertEquals("Name cannot be empty", exception.getMessage());
        }

        @ParameterizedTest
        @ValueSource(strings = {"invalid", "no-at-sign", "@nodomain.com", ""})
        @DisplayName("Should throw exception when email format is invalid")
        void shouldThrowWhenEmailInvalid(String invalidEmail) {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.createUser(TEST_NAME, invalidEmail, TEST_AGE)
            );

            assertEquals(String.format("Invalid email format: %s", invalidEmail), exception.getMessage());
        }

        @ParameterizedTest
        @CsvSource({"-1", "151"})
        @DisplayName("Should throw exception when age is out of range")
        void shouldThrowWhenAgeInvalid(int invalidAge) {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.createUser(TEST_NAME, TEST_EMAIL, invalidAge)
            );

            assertEquals(String.format("Age must be between 0 and 150, got: %d", invalidAge), exception.getMessage());
        }

    }

    @Nested
    @DisplayName("Get User Tests")
    class GetUserTests {

        @Test
        @DisplayName("Should get user by ID")
        void shouldGetUserById() {
            UUID id = UUID.randomUUID();
            User expectedUser = new User(TEST_NAME, TEST_EMAIL, TEST_AGE);

            when(userDao.findById(id)).thenReturn(Optional.of(expectedUser));

            User result = userService.getUserById(id);

            assertNotNull(result);
            assertEquals(TEST_NAME, result.getName());
            assertEquals(TEST_EMAIL, result.getEmail());
            verify(userDao).findById(id);
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void shouldThrowWhenUserNotFound() {
            UUID randomId = UUID.randomUUID();
            when(userDao.findById(randomId)).thenReturn(Optional.empty());

            EntityNotFoundException exception = assertThrows(
                    EntityNotFoundException.class,
                    () -> userService.getUserById(randomId)
            );

            assertEquals(String.format( "User not found with id: %s", randomId), exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception when ID is null")
        void shouldThrowWhenIdIsNull() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.getUserById(null)
            );

            assertEquals("Invalid user ID", exception.getMessage());
            verify(userDao, never()).findById(any());
        }
    }

    @Nested
    @DisplayName("Get All Users Tests")
    class GetAllUsersTests {

        @Test
        @DisplayName("Should return all users")
        void shouldReturnAllUsers() {
            User user1 = new User("User1", "u1@test.com", 20);
            User user2 = new User("User2", "u2@test.com", 30);

            when(userDao.findAll()).thenReturn(List.of(user1, user2));

            List<User> result = userService.getAllUsers();

            assertEquals(2, result.size());
            assertEquals("User1", result.get(0).getName());
            assertEquals("User2", result.get(1).getName());
            verify(userDao).findAll();
        }

        @Test
        @DisplayName("Should return empty list when no users")
        void shouldReturnEmptyList() {
            when(userDao.findAll()).thenReturn(List.of());

            List<User> result = userService.getAllUsers();

            assertTrue(result.isEmpty());
        }

    }

    @Nested
    @DisplayName("Update User Tests")
    class UpdateUserTests {

        @Test
        @DisplayName("Should update user with valid data")
        void shouldUpdateUser() {
            UUID id = UUID.randomUUID();
            User existingUser = new User(TEST_EMAIL, TEST_EMAIL, TEST_AGE);
            User updatedUser = new User("New Name", "new@test.com", 30);

            when(userDao.findById(id)).thenReturn(Optional.of(existingUser));
            when(userDao.existsByEmail("new@test.com")).thenReturn(false);
            when(userDao.update(any(User.class))).thenReturn(updatedUser);

            User result = userService.updateUser(id, "New Name", "new@test.com", 30);

            assertEquals("New Name", result.getName());
            assertEquals("new@test.com", result.getEmail());
            assertEquals(30, result.getAge());

            ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
            verify(userDao).update(userCaptor.capture());

            User passedToDao = userCaptor.getValue();
            assertEquals("New Name", passedToDao.getName());
            assertEquals("new@test.com", passedToDao.getEmail());
        }


        @Test
        @DisplayName("Should throw when updating to existing email")
        void shouldThrowWhenUpdatingToExistingEmail() {
            UUID id = UUID.randomUUID();
            User existingUser = new User(TEST_NAME, TEST_EMAIL, TEST_AGE);

            when(userDao.findById(id)).thenReturn(Optional.of(existingUser));
            when(userDao.existsByEmail("taken@test.com")).thenReturn(true);

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> userService.updateUser(id, "Test", "taken@test.com", 25)
            );

            assertEquals("Email already in use: taken@test.com", exception.getMessage());
            verify(userDao, never()).update(any());
        }

        @Test
        @DisplayName("Should throw when user to update not found")
        void shouldThrowWhenUserToUpdateNotFound() {
            UUID randomId = UUID.randomUUID();
            when(userDao.findById(randomId)).thenReturn(Optional.empty());

            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    () -> userService.updateUser(randomId, TEST_NAME, TEST_EMAIL, TEST_AGE)
            );

            assertEquals(String.format("User not found with id: %s", randomId), exception.getMessage());
        }

    }

    @Nested
    @DisplayName("Delete User Tests")
    class DeleteUserTests {

        @Test
        @DisplayName("Should delete existing user")
        void shouldDeleteUser() {
            UUID id = UUID.randomUUID();
            User existingUser = new User(TEST_NAME, TEST_EMAIL, TEST_AGE);

            when(userDao.findById(id)).thenReturn(Optional.of(existingUser));
            doNothing().when(userDao).delete(id);

            assertDoesNotThrow(() -> userService.deleteUser(id));

            verify(userDao).findById(id);
            verify(userDao).delete(id);
        }

        @Test
        @DisplayName("Should throw when deleting non-existent user")
        void shouldThrowWhenDeletingNonExistentUser() {
            UUID randomId = UUID.randomUUID();
            when(userDao.findById(randomId)).thenReturn(Optional.empty());

            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    () -> userService.deleteUser(randomId)
            );

            assertEquals(String.format("User not found with id: %s", randomId), exception.getMessage());
            verify(userDao, never()).delete(any());
        }
    }
}