package com.tableorder.app;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String ownerHash = passwordEncoder.encode("Admin123!");
        String tableHash = passwordEncoder.encode("1234");

        // Update owner password with correct bcrypt hash
        jdbcTemplate.update("UPDATE users SET password = ? WHERE username = 'owner'", ownerHash);

        // Update table credentials with correct bcrypt hash
        jdbcTemplate.update("UPDATE table_credentials SET table_password = ?", tableHash);

        log.info("Seed data passwords updated with correct bcrypt hashes");
    }
}
