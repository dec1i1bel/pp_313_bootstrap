package ru.kata.spring.boot_security.demo.model;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    private String validName;
    private String validPhone;
    private String validEmail;
    private String validPassword;

    @BeforeAll
    static void setUpAll() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDownAll() {
        if (validatorFactory != null) {
            validatorFactory.close();
        }
    }

    @BeforeEach
    void setUp() {
        validName = "Тест Тестов";
        validPhone = "+79112223344";
        validEmail = "test@mail.ru";
        validPassword = "$2a$04$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";
    }

    private static boolean hasViolationOn(Set<ConstraintViolation<User>> violations, String property) {
        return violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals(property));
    }

    @DisplayName("User: valid phone formats pass validation")
    @ParameterizedTest
    @ValueSource(strings = {"+79112223344", "89112223344"})
    void validateUser_validPhone(String phone) {
        Set<ConstraintViolation<User>> violations =
                validator.validate(new User(validName, phone, validEmail, validPassword));

        String errorDetails = violations.stream()
                .map(v -> String.format("phone %s: %s (%s): %s",
                        phone, v.getPropertyPath(), v.getInvalidValue(), v.getMessage()))
                .collect(Collectors.joining("\n"));

        assertTrue(violations.isEmpty(), "Validation errors: " + errorDetails);
    }

    @DisplayName("User: null phone is allowed")
    @Test
    void validateUser_validWithNullPhone() {
        Set<ConstraintViolation<User>> violations =
                validator.validate(new User(validName, null, validEmail, validPassword));

        assertTrue(violations.isEmpty(), "Unexpected violations: " + violations);
    }

    @DisplayName("User: invalid email gives violation")
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"invalid_email", "@invalid", "inv@.ru", "a@b..ru", "a@-mail.ru", "a@mail-.ru", "a@mail.r", "a b@mail.ru"})
    void validateUser_invalidEmail(String invalidEmail) {
        Set<ConstraintViolation<User>> violations =
                validator.validate(new User(validName, validPhone, invalidEmail, validPassword));

        assertTrue(hasViolationOn(violations, "email"), "Expected violation on email: " + invalidEmail);
    }

    @DisplayName("User: invalid phone gives violation")
    @ParameterizedTest
    @ValueSource(strings = {"invalid_phone", "+7-9120fggrt", "", "567878", "size_>_12_symbols", "+7978543678543256437"})
    void validateUser_invalidPhone(String invalidPhone) {
        Set<ConstraintViolation<User>> violations =
                validator.validate(new User(validName, invalidPhone, validEmail, validPassword));

        assertTrue(hasViolationOn(violations, "phone"), "Expected violation on phone: " + invalidPhone);
    }

    @DisplayName("User: empty or blank name gives violation")
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "", " \n\t"})
    void validateUser_invalidName(String blankName) {
        Set<ConstraintViolation<User>> violations =
                validator.validate(new User(blankName, validPhone, validEmail, validPassword));

        assertTrue(hasViolationOn(violations, "name"), "Expected violation on blank name");
    }

    @DisplayName("User: name longer than 100 chars gives violation")
    @Test
    void validateUser_nameTooLong() {
        String tooLong = "a".repeat(101);
        Set<ConstraintViolation<User>> violations =
                validator.validate(new User(tooLong, validPhone, validEmail, validPassword));

        assertTrue(hasViolationOn(violations, "name"), "Expected violation on name for 101 chars");
    }

    @DisplayName("User: name of exactly 100 chars is valid")
    @Test
    void validateUser_nameMaxLength() {
        String max = "a".repeat(100);
        Set<ConstraintViolation<User>> violations =
                validator.validate(new User(max, validPhone, validEmail, validPassword));

        assertTrue(violations.isEmpty(), "Unexpected violations: " + violations);
    }

    @DisplayName("User: empty or blank password gives violation")
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "", " \n\t"})
    void validateUser_invalidPassword(String blankPassword) {
        Set<ConstraintViolation<User>> violations =
                validator.validate(new User(validName, validPhone, validEmail, blankPassword));

        assertTrue(hasViolationOn(violations, "password"), "Expected violation on password");
    }
}
