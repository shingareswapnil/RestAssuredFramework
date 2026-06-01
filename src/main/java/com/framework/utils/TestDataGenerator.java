package com.framework.utils;

import com.github.javafaker.Faker;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * TestDataGenerator - Utility to generate dynamic, realistic test data using JavaFaker.
 */
public class TestDataGenerator {

    private static final Logger log = LogManager.getLogger(TestDataGenerator.class);
    private static final Faker faker = new Faker();

    private TestDataGenerator() {}

    public static String randomFirstName() {
        return faker.name().firstName();
    }

    public static String randomLastName() {
        return faker.name().lastName();
    }

    public static String randomFullName() {
        return faker.name().fullName();
    }

    public static String randomEmail() {
        return faker.internet().emailAddress();
    }

    public static String randomPhone() {
        return faker.phoneNumber().cellPhone();
    }

    public static String randomJobTitle() {
        return faker.job().title();
    }

    public static String randomCompany() {
        return faker.company().name();
    }

    public static String randomCity() {
        return faker.address().city();
    }

    public static String randomPassword() {
        return faker.internet().password(8, 16, true, true);
    }

    public static int randomAge(int min, int max) {
        return faker.number().numberBetween(min, max);
    }

    public static String randomUUID() {
        return faker.internet().uuid();
    }

    /**
     * Returns a map representing a new user payload.
     */
    public static Map<String, Object> generateUserPayload() {
        Map<String, Object> user = new HashMap<>();
        user.put("name", randomFullName());
        user.put("job", randomJobTitle());
        log.debug("Generated user payload: {}", user);
        return user;
    }

    /**
     * Returns a map for update user payload.
     */
    public static Map<String, Object> generateUpdateUserPayload() {
        Map<String, Object> user = new HashMap<>();
        user.put("name", randomFullName());
        user.put("job", "Updated - " + randomJobTitle());
        return user;
    }

    /**
     * Returns a login payload map.
     */
    public static Map<String, String> generateLoginPayload(String email, String password) {
        Map<String, String> payload = new HashMap<>();
        payload.put("email", email);
        payload.put("password", password);
        return payload;
    }
}
