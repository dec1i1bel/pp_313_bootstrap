package ru.kata.spring.boot_security.demo.service;

import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.model.User;

import java.util.List;

public interface UserService {
    @Transactional
    void add(User user);

    @Transactional
    void add(User user, List<Long> roleIds);

    @Transactional
    void update(User user);

    @Transactional
    void update(User user, List<Long> roleIds);

    @Transactional
    void delete(long id);

    @Transactional
    User findById(long id);

    @Transactional
    User findByEmail(String email);

    @Transactional
    List<User> findAll();
}
