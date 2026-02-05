package com.strelnikova.dao;
import com.strelnikova.model.User;
import com.strelnikova.util.HibernateUtil;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
public class UserDaoImpl implements UserDao {

    @Override
    public User save(User user) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(user);
            transaction.commit();
            log.info("User saved successfully: id={}, email={}", user.getId(), user.getEmail());
            return user;
        } catch (ConstraintViolationException e) {
            handleRollback(transaction,  "Constraint violation: user with email {} already exists", user.getEmail());
            throw new RuntimeException("User with this email already exists", e);
        } catch (Exception e) {
            handleRollback(transaction, "Error saving user: {}", e.getMessage());
            throw new RuntimeException("Failed to save user", e);
        }
    }

    @Override
    public Optional<User> findById(UUID id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            User user = session.find(User.class, id);
            return Optional.ofNullable(user);
        } catch (Exception e) {
            log.error("Error finding user by id {}: {}", id, e.getMessage());
            throw new RuntimeException("Failed to find user", e);
        }
    }

    @Override
    public List<User> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<User> query = session.createQuery("FROM User u ORDER BY u.id", User.class);
            return query.list();
        } catch (Exception e) {
            log.error("Error retrieving all users: {}", e.getMessage());
            throw new RuntimeException("Failed to retrieve users", e);
        }
    }

    @Override
    public User update(User user) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            User mergedUser = session.merge(user);
            transaction.commit();
            log.info("User updated successfully: id={}", mergedUser.getId());
            return mergedUser;
        } catch (ConstraintViolationException e) {
            handleRollback(transaction, "Constraint violation on update: email {} already exists", user.getEmail());
            throw new RuntimeException("Email already in use by another user", e);
        } catch (Exception e) {
            handleRollback(transaction, "Error updating user: {}", e.getMessage());
            throw new RuntimeException("Failed to update user", e);
        }
    }

    @Override
    public void delete(UUID id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            User user = session.find(User.class, id);
            if (user != null) {
                session.remove(user);
                transaction.commit();
                log.info("User deleted successfully: id={}", id);
            } else {
                transaction.rollback();
                log.warn("Attempted to delete non-existent user: id={}", id);
                throw new RuntimeException("User not found with id: " + id);
            }
        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            } else {
                throw new RuntimeException("Failed to delete user", e);
            }
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT 1 FROM User u WHERE u.email = :email";
            return session.createQuery(hql, Integer.class)
                    .setParameter("email", email)
                    .setMaxResults(1)
                    .getResultStream()
                    .findFirst()
                    .isPresent();
        } catch (Exception e) {
            log.error("Error checking email existence: {}", e.getMessage());
            throw new RuntimeException("Failed to check email", e);
        }
    }

    private void handleRollback(Transaction transaction, String errorMessage, Object... params) {
        if (transaction != null && transaction.isActive()) {
            transaction.rollback();
        }
        log.error(errorMessage, params);
    }
}
