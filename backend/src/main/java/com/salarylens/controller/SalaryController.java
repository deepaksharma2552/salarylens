package com.salarylens.controller;

import com.salarylens.entity.Salary;
import com.salarylens.service.SalaryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * SalaryController — REST API for salary data.
 * Base path: /api/salaries
 */
@RestController
@RequestMapping("/api/salaries")
@RequiredArgsConstructor
public class SalaryController {

    private final SalaryService salaryService;

    // ── GET /api/salaries — filtered list ────────────────────────────────────
    @GetMapping
    public ResponseEntity<Map<String, Object>> getSalaries(
        @RequestParam(required = false) String company,
        @RequestParam(required = false) String level,
        @RequestParam(required = false) String role,
        @RequestParam(required = false) String location,
        @RequestParam(defaultValue = "0")   int page,
        @RequestParam(defaultValue = "50")  int size,
        @RequestParam(defaultValue = "totalCompensation") String sort
    ) {
        Page<Salary> result = salaryService.getFiltered(company, level, role, location, page, size, sort);
        return ResponseEntity.ok(Map.of(
            "data",  result.getContent().stream().map(this::toDto).collect(Collectors.toList()),
            "total", result.getTotalElements(),
            "page",  result.getNumber(),
            "pages", result.getTotalPages()
        ));
    }

    // ── GET /api/salaries/by-company/{id} ────────────────────────────────────
    @GetMapping("/by-company/{id}")
    public ResponseEntity<List<Map<String, Object>>> getByCompany(@PathVariable Long id) {
        return ResponseEntity.ok(
            salaryService.getByCompany(id).stream().map(this::toDto).collect(Collectors.toList())
        );
    }

    // ── GET /api/salaries/compare?ids=1,2,3 ─────────────────────────────────
    @GetMapping("/compare")
    public ResponseEntity<List<Object[]>> compare(@RequestParam List<Long> ids) {
        if (ids.size() > 3) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(salaryService.getComparisonData(ids));
    }

    // ── GET /api/stats ────────────────────────────────────────────────────────
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(salaryService.getStats());
    }

    // ── GET /api/filters ─────────────────────────────────────────────────────
    @GetMapping("/filters")
    public ResponseEntity<Map<String, Object>> getFilterOptions() {
        return ResponseEntity.ok(salaryService.getFilterOptions());
    }

    // ── GET /api/salaries/export — CSV download ───────────────────────────────
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportCsv() throws IOException {
        byte[] csv = salaryService.exportCsv();
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"salarylens_export.csv\"")
            .contentType(MediaType.parseMediaType("text/csv"))
            .body(csv);
    }

    // ── POST /api/salaries — submit new entry (authenticated) ─────────────────
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> submit(@Valid @RequestBody SalarySubmitRequest req) {
        Salary s = salaryService.submit(
            req.getCompanyId(), req.getLevel(), req.getRole(), req.getLocation(),
            req.getExperience(), req.getBaseSalary(), req.getBonus(), req.getStock()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(s));
    }

    // ── Admin endpoints ───────────────────────────────────────────────────────

    @GetMapping("/admin/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getPending() {
        return ResponseEntity.ok(
            salaryService.getPending().stream().map(this::toDto).collect(Collectors.toList())
        );
    }

    @PatchMapping("/admin/approve/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> approve(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(salaryService.approve(id)));
    }

    @DeleteMapping("/admin/reject/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> reject(@PathVariable Long id) {
        salaryService.reject(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/admin/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> edit(
        @PathVariable Long id,
        @RequestBody SalaryEditRequest req
    ) {
        return ResponseEntity.ok(toDto(
            salaryService.edit(id, req.getBaseSalary(), req.getBonus(), req.getStock(),
                req.getLevel(), req.getRole(), req.getLocation(), req.getExperience())
        ));
    }

    // ── Private: entity → response map ───────────────────────────────────────
    private Map<String, Object> toDto(Salary s) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id",                 s.getId());
        map.put("companyId",          s.getCompany().getId());
        map.put("companyName",        s.getCompany().getName());
        map.put("companyLogo",        s.getCompany().getLogo());
        map.put("companyColor",       s.getCompany().getColor());
        map.put("level",              s.getLevel());
        map.put("role",               s.getRole());
        map.put("location",           s.getLocation());
        map.put("experience",         s.getExperience());
        map.put("baseSalary",         s.getBaseSalary());
        map.put("bonus",              s.getBonus());
        map.put("stock",              s.getStock());
        map.put("totalCompensation",  s.getTotalCompensation());
        map.put("approved",           s.getApproved());
        map.put("createdAt",          s.getCreatedAt());
        return map;
    }

    // ── Inner request classes ─────────────────────────────────────────────────
    @Getter @Setter
    static class SalarySubmitRequest {
        @NotNull  private Long    companyId;
        @NotBlank private String  level;
        @NotBlank private String  role;
        @NotBlank private String  location;
        @Min(0) @Max(50) @NotNull private Integer experience;
        @Min(0) @NotNull private Integer baseSalary;
        @Min(0) private Integer bonus = 0;
        @Min(0) private Integer stock = 0;
    }

    @Getter @Setter
    static class SalaryEditRequest {
        private Integer baseSalary;
        private Integer bonus;
        private Integer stock;
        private String  level;
        private String  role;
        private String  location;
        private Integer experience;
    }
}
