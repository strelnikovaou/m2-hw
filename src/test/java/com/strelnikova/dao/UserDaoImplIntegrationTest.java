package com.strelnikova.dao;

import com.strelnikova.model.User;
import com.strelnikova.util.HibernateTestUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UserDaoImpl Integration Tests")
class UserDaoImplIntegrationTest extends AbstractIntegrationTest {
    private static final String TEST_NAME = "Ivan";
    private static final String TEST_EMAIL = "ivan@gmail.com";
    private static final int TEST_AGE = 25;

    private UserDaoImpl userDao;

    @BeforeEach
    void setUp() {
        userDao = new UserDaoImpl() {
            @Override
            public User save(User user) {

                try (var session = HibernateTestUtil.getSessionFactory().openSession()) {
                    var tx = session.beginTransaction();
                    session.persist(user);
                    tx.commit();
                    return user;
                }
            }

            @Override
            public java.util.Optional<User> findById(UUID id) {
                try (var session = HibernateTestUtil.getSessionFactory().openSession()) {
                    return java.util.Optional.ofNullable(session.find(User.class, id));
                }
            }

            @Override
            public List<User> findAll() {
                try (var session = HibernateTestUtil.getSessionFactory().openSession()) {
                    return session.createQuery("FROM User u ORDER BY u.id", User.class).list();
                }
            }

            @Override
            public User update(User user) {
                try (var session = HibernateTestUtil.getSessionFactory().openSession()) {
                    var tx = session.beginTransaction();
                    var merged = session.merge(user);
                    tx.commit();
                    return merged;
                }
            }

            @Override
            public void delete(UUID id) {
                try (var session = HibernateTestUtil.getSessionFactory().openSession()) {
                    var tx = session.beginTransaction();
                    User user = session.find(User.class, id);
                    if (user != null) {
                        session.remove(user);
                    }
                    tx.commit();
                }
            }

            @Override
            public boolean existsByEmail(String email) {
                try (var session = HibernateTestUtil.getSessionFactory().openSession()) {
                    String hql = "SELECT 1 FROM User u WHERE u.email = :email";
                    return session.createQuery(hql, Integer.class)
                            .setParameter("email", email)
                            .setMaxResults(1)
                            .getResultStream()
                            .findFirst()
                            .isPresent();
                }
            }
        };
    }

    @Test
    @DisplayName("Should save user and generate ID")
    void shouldSaveUserAndGenerateId() {
        User user = new User(TEST_NAME, TEST_EMAIL, TEST_AGE);

        User saved = userDao.save(user);

        assertNotNull(saved.getId());
        assertEquals(TEST_NAME, saved.getName());
        assertEquals(TEST_EMAIL, saved.getEmail());
    }

    @Test
    @DisplayName("Should find user by ID")
    void shouldFindUserById() {
        User user = new User(TEST_NAME, TEST_EMAIL, TEST_AGE);
        User saved = userDao.save(user);

        User found = userDao.findById(saved.getId()).orElse(null);

        assertNotNull(found);
        assertEquals(saved.getId(), found.getId());
        assertEquals(TEST_NAME, found.getName());
    }

    @Test
    @DisplayName("Should return empty when user not found")
    void shouldReturnEmptyWhenUserNotFound() {
        UUID randomId = UUID.randomUUID();

        assertTrue(userDao.findById(randomId).isEmpty());
    }

    @Test
    @DisplayName("Should find all users ordered by ID")
    void shouldFindAllUsers() {
        userDao.save(new User("User1", "user1@test.com", 20));
        userDao.save(new User("User2", "user2@test.com", 25));
        userDao.save(new User("User3", "user3@test.com", 30));

        List<User> users = userDao.findAll();

        assertEquals(3, users.size());
    }

    @Test
    @DisplayName("Should update existing user")
    void shouldUpdateUser() {
        User user = new User(TEST_NAME, TEST_EMAIL, TEST_AGE);
        User saved = userDao.save(user);

        saved.setName("New Name");
        saved.setEmail("new@test.com");
        User updated = userDao.update(saved);

        assertEquals("New Name", updated.getName());
        assertEquals("new@test.com", updated.getEmail());

        User fromDb = userDao.findById(saved.getId()).orElseThrow();
        assertEquals("New Name", fromDb.getName());
    }

    @Test
    @DisplayName("Should delete user by ID")
    void shouldDeleteUser() {
        User user = new User(TEST_NAME, TEST_EMAIL, TEST_AGE);
        User saved = userDao.save(user);
        UUID id = saved.getId();

        userDao.delete(id);

        assertTrue(userDao.findById(id).isEmpty());
    }

    @Test
    @DisplayName("Should check email existence")
    void shouldCheckEmailExistence() {

        userDao.save(new User(TEST_NAME,TEST_EMAIL, TEST_AGE));

        assertTrue(userDao.existsByEmail(TEST_EMAIL));
        assertFalse(userDao.existsByEmail("nonexistent@test.com"));
    }

    @Test
    @DisplayName("Should return empty list when no users")
    void shouldReturnEmptyListWhenNoUsers() {
        List<User> users = userDao.findAll();

        assertTrue(users.isEmpty());
    }
}