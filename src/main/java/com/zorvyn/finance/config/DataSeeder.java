package com.zorvyn.finance.config;

import com.zorvyn.finance.model.*;
import com.zorvyn.finance.repository.FinancialRecordRepository;
import com.zorvyn.finance.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final FinancialRecordRepository recordRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      FinancialRecordRepository recordRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.recordRepository = recordRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        // Only seed if the database is empty (don't want duplicates on every restart!)
        if (userRepository.count() > 0) {
            log.info("Database already seeded. Skipping initial data load.");
            return;
        }

        log.info("Starting demo data seeding process...");
        
        // Seed some core users
        User admin = User.builder()
                .name("Aryan - Root Admin") // Personalized name
                .email("admin@zorvyn.com")
                .passwordHash(passwordEncoder.encode("Admin@System32")) // "Serious" password
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();

        User analyst = User.builder()
                .name("Vikram Finance") 
                .email("analyst@zorvyn.com")
                .passwordHash(passwordEncoder.encode("Analyze!Me"))
                .role(Role.ANALYST)
                .status(UserStatus.ACTIVE)
                .build();

        User viewer = User.builder()
                .name("Sample Viewer")
                .email("viewer@zorvyn.com")
                .passwordHash(passwordEncoder.encode("Viewer123"))
                .role(Role.VIEWER)
                .status(UserStatus.ACTIVE)
                .build();

        userRepository.save(admin);
        userRepository.save(analyst);
        userRepository.save(viewer);

        log.info("Users seeded. Now adding sample financial transactions...");
        LocalDate today = LocalDate.now();

        // Admin records (Fixed assets & salary)
        recordRepository.save(FinancialRecord.builder()
                .amount(new BigDecimal("75000.00")).type(RecordType.INCOME).category("Salary")
                .date(today.minusDays(30)).notes("Full-time development salary (March)")
                .createdBy(admin).build());

        recordRepository.save(FinancialRecord.builder()
                .amount(new BigDecimal("1250.50")).type(RecordType.EXPENSE).category("Subscription")
                .date(today.minusDays(25)).notes("AWS Cloud Hosting & Domain (Zorvyn)")
                .createdBy(admin).build());

        recordRepository.save(FinancialRecord.builder()
                .amount(new BigDecimal("4500.00")).type(RecordType.INCOME).category("Freelance")
                .date(today.minusDays(15)).notes("Landing page project for local client")
                .createdBy(admin).build());

        // Analyst records (Specific expenses)
        recordRepository.save(FinancialRecord.builder()
                .amount(new BigDecimal("320.00")).type(RecordType.EXPENSE).category("Travel")
                .date(today.minusDays(10)).notes("Uber to business conference")
                .createdBy(analyst).build());

        recordRepository.save(FinancialRecord.builder()
                .amount(new BigDecimal("150.75")).type(RecordType.EXPENSE).category("Food")
                .date(today.minusDays(5)).notes("Quick lunch at Starbucks (Market Square)")
                .createdBy(analyst).build());

        recordRepository.save(FinancialRecord.builder()
                .amount(new BigDecimal("12000.00")).type(RecordType.INCOME).category("Dividends")
                .date(today.minusDays(2)).notes("Quarterly stock market returns")
                .createdBy(analyst).build());

        // A few more for trends
        for (int i = 1; i <= 5; i++) {
            recordRepository.save(FinancialRecord.builder()
                .amount(new BigDecimal(100 * i + ".00")).type(RecordType.EXPENSE).category("Utility")
                .date(today.minusDays(i + 1)).notes("Utility bill payment #" + i)
                .createdBy(admin).build());
        }

        log.info("Seeding complete. Ready to explore data.");
    }
}
