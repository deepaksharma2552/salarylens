package com.salarylens.service;

import com.salarylens.entity.*;
import com.salarylens.repository.*;
import com.opencsv.CSVWriter;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.util.List;
import java.util.Map;

/**
 * SalaryService — all business logic lives here, not in controllers.
 * Uses @Transactional to ensure Hibernate sessions are managed correctly.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalaryService {

    private final SalaryRepository  salaryRepo;
    private final CompanyRepository  companyRepo;

    // ── Dashboard: filtered + paginated ──────────────────────────────────────

    public Page<Salary> getFiltered(String companyName, String level, String role,
                                    String location, int page, int size, String sort) {
        // Whitelist sort field to prevent injection
        String sortField = List.of("baseSalary","totalCompensation","experience","createdAt")
            .contains(sort) ? sort : "totalCompensation";

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, sortField));

        return salaryRepo.findFiltered(
            blankToNull(companyName),
            blankToNull(level),
            blankToNull(role),
            blankToNull(location),
            pageable
        );
    }

    // ── By company ────────────────────────────────────────────────────────────

    public List<Salary> getByCompany(Long companyId) {
        if (!companyRepo.existsById(companyId)) {
            throw new EntityNotFoundException("Company not found: " + companyId);
        }
        return salaryRepo.findByCompanyIdAndApprovedTrueOrderByExperienceAsc(companyId);
    }

    // ── Submit new salary (pending approval) ──────────────────────────────────

    @Transactional
    public Salary submit(Long companyId, String level, String role, String location,
                         int experience, int baseSalary, int bonus, int stock) {
        Company company = companyRepo.findById(companyId)
            .orElseThrow(() -> new EntityNotFoundException("Company not found: " + companyId));

        Salary salary = Salary.builder()
            .company(company)
            .level(level)
            .role(role)
            .location(location)
            .experience(experience)
            .baseSalary(baseSalary)
            .bonus(bonus)
            .stock(stock)
            .approved(false)  // awaits admin review
            .build();

        return salaryRepo.save(salary);  // @PrePersist computes totalCompensation
    }

    // ── Admin: pending list ───────────────────────────────────────────────────

    public List<Salary> getPending() {
        return salaryRepo.findByApprovedFalseOrderByCreatedAtDesc();
    }

    // ── Admin: approve ────────────────────────────────────────────────────────

    @Transactional
    public Salary approve(Long id) {
        Salary s = salaryRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Salary not found: " + id));
        s.setApproved(true);
        return salaryRepo.save(s);
    }

    // ── Admin: reject (delete) ────────────────────────────────────────────────

    @Transactional
    public void reject(Long id) {
        if (!salaryRepo.existsById(id)) {
            throw new EntityNotFoundException("Salary not found: " + id);
        }
        salaryRepo.deleteById(id);
    }

    // ── Admin: edit ───────────────────────────────────────────────────────────

    @Transactional
    public Salary edit(Long id, Integer baseSalary, Integer bonus, Integer stock,
                       String level, String role, String location, Integer experience) {
        Salary s = salaryRepo.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Salary not found: " + id));
        if (baseSalary != null) s.setBaseSalary(baseSalary);
        if (bonus      != null) s.setBonus(bonus);
        if (stock      != null) s.setStock(stock);
        if (level      != null) s.setLevel(level);
        if (role       != null) s.setRole(role);
        if (location   != null) s.setLocation(location);
        if (experience != null) s.setExperience(experience);
        return salaryRepo.save(s);  // @PreUpdate recomputes totalCompensation
    }

    // ── Global stats ──────────────────────────────────────────────────────────

    public Map<String, Object> getStats() {
        Object[] row = salaryRepo.globalStats();
        return Map.of(
            "avgBaseSalary",        row[0],
            "avgTotalCompensation", row[1],
            "maxBaseSalary",        row[2],
            "maxTotalCompensation", row[3],
            "avgExperience",        row[4],
            "totalSubmissions",     row[5]
        );
    }

    // ── Filter options ────────────────────────────────────────────────────────

    public Map<String, Object> getFilterOptions() {
        return Map.of(
            "levels",    salaryRepo.findDistinctLevels(),
            "roles",     salaryRepo.findDistinctRoles(),
            "locations", salaryRepo.findDistinctLocations()
        );
    }

    // ── Comparison data ───────────────────────────────────────────────────────

    public List<Object[]> getComparisonData(List<Long> companyIds) {
        return salaryRepo.findComparisonData(companyIds);
    }

    // ── CSV Export ────────────────────────────────────────────────────────────

    public byte[] exportCsv() throws IOException {
        List<Salary> salaries = salaryRepo.findAllApprovedForExport();

        StringWriter sw = new StringWriter();
        try (CSVWriter writer = new CSVWriter(sw)) {
            // Header row
            writer.writeNext(new String[]{
                "ID", "Company", "Level", "Role", "Location",
                "Experience (yrs)", "Base Salary", "Bonus", "Stock (4yr)", "Total Comp", "Submitted"
            });

            // Data rows
            for (Salary s : salaries) {
                writer.writeNext(new String[]{
                    String.valueOf(s.getId()),
                    s.getCompany().getName(),
                    s.getLevel(),
                    s.getRole(),
                    s.getLocation(),
                    String.valueOf(s.getExperience()),
                    String.valueOf(s.getBaseSalary()),
                    String.valueOf(s.getBonus()),
                    String.valueOf(s.getStock()),
                    String.valueOf(s.getTotalCompensation()),
                    s.getCreatedAt().toString()
                });
            }
        }

        return sw.toString().getBytes();
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
