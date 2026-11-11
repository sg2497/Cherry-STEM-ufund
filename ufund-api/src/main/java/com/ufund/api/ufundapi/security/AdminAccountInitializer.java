package com.ufund.api.ufundapi.security;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.repository.UserRepository;

/** Sets the admin account's password from the environment the first time the backend starts. */
@Component
public class AdminAccountInitializer implements ApplicationRunner {
    private static final Logger logger = LoggerFactory.getLogger(AdminAccountInitializer.class);

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public AdminAccountInitializer(UserRepository users, PasswordEncoder passwordEncoder,
                                   @Value("${ufund.admin.email}") String adminEmail,
                                   @Value("${ufund.admin.password}") String adminPassword) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        Optional<User> found = users.findByUsername("admin");
        if (found.isEmpty() || found.get().getPassword() != null) {
            return; // no admin, or it already has a password
        }
        if (adminPassword.length() < 12
                || adminPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            logger.warn("The admin account has no password. Set UFUND_ADMIN_PASSWORD "
                + "(12+ characters, at most 72 bytes) and restart.");
            return;
        }
        User admin = found.get();
        admin.setEmail(adminEmail.trim().toLowerCase(Locale.ROOT));
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setEmailVerified(true);
        users.save(admin);
        logger.info("Admin password set from UFUND_ADMIN_PASSWORD.");
    }
}