package com.salarylens.controller;

import com.salarylens.entity.Company;
import com.salarylens.repository.CompanyRepository;
import com.salarylens.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

// ─────────────────────────────────────────────────────────────────────────────
// CompanyController
// ─────────────────────────────────────────────────────────────────────────────
@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
class CompanyController {

    private final CompanyRepository companyRepo;

    /** GET /api/companies — list all companies */
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAll() {
        return ResponseEntity.ok(
            companyRepo.findAllByOrderByNameAsc().stream()
                .map(c -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id",       c.getId());
                    m.put("name",     c.getName());
                    m.put("logo",     c.getLogo());
                    m.put("industry", c.getIndustry());
                    m.put("color",    c.getColor());
                    m.put("salaryCount", c.getSalaries() != null
                        ? c.getSalaries().stream().filter(Company::isApproved).count() : 0);
                    return m;
                }).collect(Collectors.toList())
        );
    }

    /** GET /api/companies/{id} — single company detail */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id) {
        return companyRepo.findById(id)
            .map(c -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id",       c.getId());
                m.put("name",     c.getName());
                m.put("logo",     c.getLogo());
                m.put("industry", c.getIndustry());
                m.put("color",    c.getColor());
                return ResponseEntity.ok(m);
            })
            .orElse(ResponseEntity.notFound().build());
    }

    /** POST /api/companies — admin only */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Company> create(@Valid @RequestBody CompanyRequest req) {
        Company c = Company.builder()
            .name(req.getName())
            .industry(req.getIndustry())
            .logo(req.getLogo())
            .color(req.getColor())
            .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(companyRepo.save(c));
    }

    @Getter @Setter
    static class CompanyRequest {
        @NotBlank private String name;
        @NotBlank private String industry;
        private String logo;
        private String color;
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// AuthController
// ─────────────────────────────────────────────────────────────────────────────
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
class AuthController {

    private final AuthService authService;

    /** POST /api/auth/register */
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody AuthRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(authService.register(req.getEmail(), req.getPassword()));
    }

    /** POST /api/auth/login */
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody AuthRequest req) {
        return ResponseEntity.ok(authService.login(req.getEmail(), req.getPassword()));
    }

    @Getter @Setter
    static class AuthRequest {
        @Email @NotBlank  private String email;
        @NotBlank @Size(min = 6) private String password;
    }
}
