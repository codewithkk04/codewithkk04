package codewithkk.backend.config;

import codewithkk.backend.entity.User;
import codewithkk.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private static final String DEFAULT_ADMIN_EMAIL = "admin@codewithkk.com";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String configuredEmail;

    @Value("${app.admin.password:}")
    private String configuredPassword;

    @Override
    public void run(String... args) {
        String email = isBlank(configuredEmail) ? DEFAULT_ADMIN_EMAIL : configuredEmail.trim();
        String password = isBlank(configuredPassword) ? DEFAULT_ADMIN_PASSWORD : configuredPassword;

        if (DEFAULT_ADMIN_PASSWORD.equals(password)) {
            log.warn("""
                    =================================================================
                    Seeded admin is using the DEFAULT password. Set ADMIN_PASSWORD
                    (and ADMIN_EMAIL if you like) before going live.
                    =================================================================""");
        }

        if (!userRepository.existsByEmail(email)) {
            User admin = new User();
            admin.setName("Admin");
            admin.setEmail(email);
            admin.setPassword(passwordEncoder.encode(password));
            admin.setRole("ROLE_ADMIN");
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);
            log.info("Seeded admin account: {}", email);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
