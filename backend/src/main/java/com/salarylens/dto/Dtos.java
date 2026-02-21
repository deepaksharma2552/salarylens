package com.salarylens.dto;

import com.salarylens.entity.Salary;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

// ═══════════════════════════════════════════════════════════════════════════
// REQUEST DTOs — incoming JSON payloads
// ═══════════════════════════════════════════════════════════════════════════

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class SalaryRequest {
    @NotNull  private Long    companyId;
    @NotBlank private String  level;
    @NotBlank private String  role;
    @NotBlank private String  location;
    @Min(0) @Max(50) @NotNull private Integer experience;
    @Min(0) @NotNull private Integer baseSalary;
    @Min(0) @Builder.Default private Integer bonus = 0;
    @Min(0) @Builder.Default private Integer stock = 0;
}

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class CompanyRequest {
    @NotBlank private String name;
    @NotBlank private String industry;
    private String logo;
    private String color;
}

// ═══════════════════════════════════════════════════════════════════════════
// RESPONSE DTOs — outgoing JSON shapes (never expose raw entities)
// ═══════════════════════════════════════════════════════════════════════════

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class SalaryResponse {
    private Long          id;
    private Long          companyId;
    private String        companyName;
    private String        companyLogo;
    private String        companyColor;
    private String        level;
    private String        role;
    private String        location;
    private Integer       experience;
    private Integer       baseSalary;
    private Integer       bonus;
    private Integer       stock;
    private Integer       totalCompensation;
    private Boolean       approved;
    private LocalDateTime createdAt;

    public static SalaryResponse from(Salary s) {
        return SalaryResponse.builder()
            .id(s.getId())
            .companyId(s.getCompany().getId())
            .companyName(s.getCompany().getName())
            .companyLogo(s.getCompany().getLogo())
            .companyColor(s.getCompany().getColor())
            .level(s.getLevel())
            .role(s.getRole())
            .location(s.getLocation())
            .experience(s.getExperience())
            .baseSalary(s.getBaseSalary())
            .bonus(s.getBonus())
            .stock(s.getStock())
            .totalCompensation(s.getTotalCompensation())
            .approved(s.getApproved())
            .createdAt(s.getCreatedAt())
            .build();
    }
}

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class CompanyResponse {
    private Long   id;
    private String name;
    private String logo;
    private String industry;
    private String color;
    private Long   salaryCount;
}

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class StatsResponse {
    private Double avgBaseSalary;
    private Double avgTotalCompensation;
    private Integer maxBaseSalary;
    private Integer maxTotalCompensation;
    private Double  avgExperience;
    private Long    totalSubmissions;
}

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class PagedResponse<T> {
    private List<T> data;
    private long    total;
    private int     page;
    private int     pages;
    private int     size;
}

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class FilterOptionsResponse {
    private List<String> levels;
    private List<String> roles;
    private List<String> locations;
}

// ── Auth DTOs ─────────────────────────────────────────────────────────────────

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
class RegisterRequest {
    @Email @NotBlank private String email;
    @NotBlank @Size(min = 6) private String password;
}

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
class LoginRequest {
    @Email @NotBlank private String email;
    @NotBlank private String password;
}

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class AuthResponse {
    private String token;
    private String email;
    private String role;
}
