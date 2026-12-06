package ru.kata.spring.boot_security.demo.dao;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.tools.Logger;

import java.util.List;

@Repository
public class UserDaoImp implements UserDao {

//    Аннотация внедрит EntityManager
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public void add(User user) {
        entityManager.persist(user);
    }

    @Override
    @Transactional
    public void update(User user) {
        entityManager.merge(user);
    }

    @Override
    @Transactional
    public void delete(long id) {
        User user = findById(id);

        if (user != null) {
            entityManager.remove(user);
        }
    }

    @Override
    public User findById(long id) {
        return entityManager.find(User.class, id);
    }

    @Override
    public User findByEmail(String email) {
        try {
            return (User) entityManager.createQuery("FROM User u WHERE u.email = :email")
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException e) {
            Logger.log(
                    "user-dao",
                    String.format("User not found by email %s. %s", email, e.getMessage()),
                    "ERROR",
                    getClass().getName()
            );
            return null;
        } catch (Exception e) {
            Logger.log(
                    "user-dao",
                    String.format("Error finding user by email %s. %s", email, e.getMessage()),
                    "ERROR",
                    getClass().getName()
            );
            return null;
        }
    }

    @Override
    public List<User> findAll() {
        return entityManager.createQuery("from User", User.class).getResultList();
    }
}
