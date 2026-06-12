package com.example.test;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SensitiveLoggingTest {
    private static final Logger log = LoggerFactory.getLogger(SensitiveLoggingTest.class);

    static class LoginRequest {
        String password;
        String token;
        String username;
        String secretKey;
        String accessKey;

        public String getPassword() { return password; }
        public String getToken() { return token; }
        public String getUsername() { return username; }
        public String getSecretKey() { return secretKey; }
        public String getAccessKey() { return accessKey; }
    }

    public void badCases(LoginRequest req) {
        // ruleid: sensitive-info-logging
        log.info("User login with password: " + req.password);

        // ruleid: sensitive-info-logging
        log.debug("token=" + req.token);

        // ruleid: sensitive-info-logging
        log.warn("secret key leaked: " + req.secretKey);

        // ruleid: sensitive-info-logging
        log.error("Failed auth with accessKey: " + req.accessKey);

        // ruleid: sensitive-info-logging
        log.info("Request data: " + req.getPassword());

        // ruleid: sensitive-info-logging
        log.debug("Auth: " + req.getToken());
    }

    public void goodCases(LoginRequest req) {
        // ok: sensitive-info-logging
        log.info("User login: " + req.username);

        // ok: sensitive-info-logging
        log.debug("Request from user: " + req.getUsername());

        // ok: sensitive-info-logging
        log.info("User authenticated successfully");

        // ok: sensitive-info-logging
        log.warn("Login failed for user: {}", req.username);
    }
}
