package ru.kata.spring.boot_security.demo;

import ru.kata.spring.boot_security.demo.dao.UserDaoImp;

public class Main {
    public static void main(String[] args) {
        new UserDaoImp().findByEmail("dsfs");
    }
}
