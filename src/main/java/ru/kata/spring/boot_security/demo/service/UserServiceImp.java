package ru.kata.spring.boot_security.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.dao.UserDao;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;

import javax.persistence.EntityNotFoundException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserServiceImp implements UserService, UserDetailsService {

    private final UserDao userDao;
    private final RoleService roleService;

    @Autowired
    public UserServiceImp(UserDao userDao, RoleService roleService) {
        this.userDao = userDao;
        this.roleService = roleService;
    }

    @Transactional
    @Override
    public void add(User user) {
        userDao.add(user);
    }

    @Override
    @Transactional
    public void add(User user, List<Long> roleIds) {
        user.setRoles(loadRoles(roleIds));
        userDao.add(user);
    }

    /**
     * Обновляет пользователя, роли не трогает
     */
    @Transactional
    @Override
    public void update(User user) {
        userDao.update(user);
    }

    /**
     * Обновляет пользователя и его роли. Если список пуст, то пользователь остаётся без ролей
     */
    @Override
    @Transactional
    public void update(User user, List<Long> roleIds) {
        user.setRoles(loadRoles(roleIds));
        userDao.update(user);
    }

    @Override
    @Transactional
    public void delete(long id) {
        userDao.delete(id);
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(long id) {
        return userDao.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userDao.findByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userDao.findAll();
    }

    private Set<Role> loadRoles(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }

        return ids.stream()
                .map(id -> {
                    if (id == null || id <= 0) {
                        throw new IllegalArgumentException("Incorrect role id: " + id + " in list");
                    }
                    Role role = roleService.findById(id);
                    if (role == null) {
                        throw new EntityNotFoundException("Role not found by id: " + id);
                    }
                    return role;
                })
                .collect(Collectors.toSet());
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userDao.findByEmail(email);

        if (user == null) {
            throw new UsernameNotFoundException(String.format(
                    "Пользователь не найден по email %s",
                    email
            ));
        }

        return user;
    }
}
