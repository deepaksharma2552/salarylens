package com.salarylens.config;

import com.salarylens.entity.*;
import com.salarylens.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * DataSeeder — runs on application startup.
 * Seeds companies, sample salary data, and a default admin account
 * if the database is empty.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final CompanyRepository companyRepo;
    private final SalaryRepository  salaryRepo;
    private final UserRepository    userRepo;
    private final PasswordEncoder   passwordEncoder;

    @Override
    public void run(String... args) {
        if (companyRepo.count() > 0) {
            log.info("Database already seeded — skipping.");
            return;
        }

        log.info("Seeding database...");

        // ── Admin user ────────────────────────────────────────────────────────
        userRepo.save(User.builder()
            .email("admin@salarylens.com")
            .password(passwordEncoder.encode("admin123"))
            .role(User.Role.ADMIN)
            .build());

        // ── Companies ─────────────────────────────────────────────────────────
        Company google    = save("Google",    "G", "Big Tech",    "#4285F4");
        Company microsoft = save("Microsoft", "M", "Big Tech",    "#00A4EF");
        Company amazon    = save("Amazon",    "A", "Big Tech",    "#FF9900");
        Company meta      = save("Meta",      "f", "Big Tech",    "#0866FF");
        Company apple     = save("Apple",     "", "Big Tech",    "#555555");
        Company netflix   = save("Netflix",   "N", "Streaming",   "#E50914");
        Company stripe    = save("Stripe",    "S", "Fintech",     "#635BFF");
        Company airbnb    = save("Airbnb",    "✦", "Travel Tech", "#FF5A5F");

        // ── Salary Data ───────────────────────────────────────────────────────
        List<Object[]> rows = List.of(
            // company,   level,          role,              location,        exp, base,    bonus,  stock
            new Object[]{google,   "L3", "SDE",              "San Francisco",  1,  140000,  15000,  50000},
            new Object[]{google,   "L4", "SDE",              "San Francisco",  3,  185000,  25000, 100000},
            new Object[]{google,   "L5", "SDE",              "San Francisco",  6,  230000,  40000, 180000},
            new Object[]{google,   "L6", "SDE",              "San Francisco",  9,  290000,  60000, 300000},
            new Object[]{google,   "L7", "SDE",              "San Francisco", 13,  360000,  90000, 500000},
            new Object[]{google,   "L5", "Data Scientist",   "New York",       5,  210000,  35000, 160000},
            new Object[]{google,   "L4", "DevOps",           "Seattle",        4,  175000,  22000,  90000},
            new Object[]{google,   "L5", "Product Manager",  "San Francisco",  7,  220000,  45000, 200000},

            new Object[]{microsoft,"SDE I",        "SDE",  "Seattle",  1,  130000, 14000,  40000},
            new Object[]{microsoft,"SDE II",       "SDE",  "Seattle",  3,  168000, 22000,  90000},
            new Object[]{microsoft,"Senior SDE",   "SDE",  "Seattle",  6,  210000, 35000, 160000},
            new Object[]{microsoft,"Principal SDE","SDE",  "Seattle", 10,  280000, 55000, 280000},
            new Object[]{microsoft,"Staff SDE",    "SDE",  "Seattle", 14,  330000, 75000, 420000},

            new Object[]{amazon,   "L4","SDE","Seattle", 1,  125000, 20000,  60000},
            new Object[]{amazon,   "L5","SDE","Seattle", 3,  162000, 28000, 110000},
            new Object[]{amazon,   "L6","SDE","Seattle", 6,  205000, 40000, 200000},
            new Object[]{amazon,   "L7","SDE","Seattle",10,  260000, 60000, 350000},
            new Object[]{amazon,   "L6","DevOps","Austin", 7, 195000, 35000, 180000},

            new Object[]{meta, "E3","SDE","Menlo Park", 1,  145000, 12000,  55000},
            new Object[]{meta, "E4","SDE","Menlo Park", 3,  192000, 22000, 115000},
            new Object[]{meta, "E5","SDE","Menlo Park", 6,  245000, 45000, 230000},
            new Object[]{meta, "E6","SDE","Menlo Park",10,  320000, 70000, 400000},
            new Object[]{meta, "E7","SDE","Menlo Park",14,  400000,100000, 650000},

            new Object[]{apple,"ICT2","SDE","Cupertino", 1,  138000, 18000,  45000},
            new Object[]{apple,"ICT3","SDE","Cupertino", 3,  178000, 28000,  95000},
            new Object[]{apple,"ICT4","SDE","Cupertino", 6,  225000, 40000, 165000},
            new Object[]{apple,"ICT5","SDE","Cupertino", 9,  280000, 58000, 260000},

            new Object[]{netflix,"L4","SDE","Los Gatos", 2,  210000,0, 80000},
            new Object[]{netflix,"L5","SDE","Los Gatos", 5,  280000,0,140000},
            new Object[]{netflix,"L6","SDE","Los Gatos", 8,  360000,0,220000},
            new Object[]{netflix,"L7","SDE","Los Gatos",12,  450000,0,350000},

            new Object[]{stripe,"L2","SDE","San Francisco", 1,  148000,16000,  65000},
            new Object[]{stripe,"L3","SDE","San Francisco", 3,  195000,25000, 120000},
            new Object[]{stripe,"L4","SDE","San Francisco", 6,  250000,40000, 220000},
            new Object[]{stripe,"L5","SDE","San Francisco", 9,  320000,60000, 380000},

            new Object[]{airbnb,"L3","SDE","San Francisco", 2,  155000,18000,  70000},
            new Object[]{airbnb,"L4","SDE","San Francisco", 4,  200000,28000, 130000},
            new Object[]{airbnb,"L5","SDE","San Francisco", 7,  255000,42000, 230000}
        );

        for (Object[] r : rows) {
            Salary s = Salary.builder()
                .company((Company) r[0])
                .level((String)    r[1])
                .role((String)     r[2])
                .location((String) r[3])
                .experience((int)  r[4])
                .baseSalary((int)  r[5])
                .bonus((int)       r[6])
                .stock((int)       r[7])
                .approved(true)
                .build();
            salaryRepo.save(s);
        }

        log.info("✅ Seeded {} companies, {} salaries, 1 admin user",
            companyRepo.count(), salaryRepo.count());
    }

    private Company save(String name, String logo, String industry, String color) {
        return companyRepo.save(Company.builder()
            .name(name).logo(logo).industry(industry).color(color).build());
    }
}
