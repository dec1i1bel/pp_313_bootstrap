package ru.kata.spring.boot_security.demo.service;

import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.model.Role;

import java.util.List;
import java.util.Set;

public interface RoleService {
    @Transactional
    void add(Role role);

    @Transactional
    void update(Role role);

    @Transactional
    void delete(long id);

    @Transactional
    List<Role> findAll();

    @Transactional
    Role findByName(String name);

    @Transactional
    Role findById(long id);

    @Transactional
    Set<Role> findSetByIds(List<Long> ids);
}
