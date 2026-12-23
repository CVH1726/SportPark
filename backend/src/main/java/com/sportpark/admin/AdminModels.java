package com.sportpark.admin;

import com.sportpark.group.JoinPolicy;
import com.sportpark.park.CrowdLevel;
import com.sportpark.user.Role;
import com.sportpark.common.SkillLevel;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Dữ liệu vào/ra của khu vực quản trị. status: "visible" | "hidden" | "cancelled" (người dùng: "active" | "locked"). */
public final class AdminModels {

    private AdminModels() {
    }

    public record StatusChange(@NotEmpty List<Long> ids, boolean off) {
    }

    public record ActivityRow(Long id, String title, String sport, String park, String parkSlug, String meetingPoint,
                              LocalDate date, String startTime, String endTime, String schedule, SkillLevel level,
                              String levelLabel, String organizer, int costAmount, long currentParticipants,
                              int maxParticipants, String equipmentNote, String description, String image,
                              String status) {
    }

    public record ActivityInput(
            @NotBlank @Size(max = 200) String title,
            @NotBlank String sport,
            @NotBlank String parkSlug,
            @Size(max = 255) String meetingPoint,
            @NotNull LocalDate date,
            @NotNull LocalTime startTime,
            @NotNull LocalTime endTime,
            @Size(max = 150) String schedule,
            @NotNull SkillLevel level,
            @Size(max = 150) String organizer,
            @Min(0) @Max(10_000_000) int costAmount,
            @Min(1) @Max(5000) int maxParticipants,
            @Size(max = 500) String equipmentNote,
            @Size(max = 2000) String description,
            @Size(max = 500) String image) {
    }

    public record ParkRow(Long id, String slug, String name, String ward, String district, String address,
                          String openHours, String areaSize, CrowdLevel crowdLevel, BigDecimal rating,
                          Double latitude, Double longitude, String description, List<String> facilities,
                          List<String> sports, String image, String status) {
    }

    public record ParkInput(
            @NotBlank @Size(max = 150) String name,
            @Size(max = 100) String ward,
            @Size(max = 100) String district,
            @Size(max = 255) String address,
            @Size(max = 100) String openHours,
            @Size(max = 60) String areaSize,
            CrowdLevel crowdLevel,
            @DecimalMin("0") @DecimalMax("5") BigDecimal rating,
            @DecimalMin("-90") @DecimalMax("90") Double latitude,
            @DecimalMin("-180") @DecimalMax("180") Double longitude,
            @Size(max = 2000) String description,
            List<@NotBlank @Size(max = 500) String> facilities,
            List<String> sports,
            @Size(max = 500) String image) {
    }

    public record GroupRow(Long id, String name, String sport, String park, String parkSlug, String leader,
                           String leaderEmail, LocalDate foundedOn, long members, Integer maxMembers,
                           JoinPolicy joinPolicy, String schedule, String level, String fee, String meetingPoint,
                           String description, List<String> highlights, List<String> rules, String image,
                           String status) {
    }

    public record GroupInput(
            @NotBlank @Size(max = 150) String name,
            @NotBlank String sport,
            @NotBlank String parkSlug,
            @NotBlank @Email String leaderEmail,
            LocalDate foundedOn,
            @Min(2) @Max(5000) Integer maxMembers,
            @NotNull JoinPolicy joinPolicy,
            @Size(max = 150) String schedule,
            @Size(max = 80) String level,
            @Size(max = 150) String fee,
            @Size(max = 255) String meetingPoint,
            @Size(max = 2000) String description,
            List<@NotBlank @Size(max = 500) String> highlights,
            List<@NotBlank @Size(max = 500) String> rules,
            @Size(max = 500) String image) {
    }

    public record NewsRow(Long id, String title, String category, LocalDate date, String summary,
                          List<String> content, String image, String status) {
    }

    public record NewsInput(
            @NotBlank @Size(max = 255) String title,
            @NotBlank @Size(max = 50) String category,
            @NotNull LocalDate date,
            @Size(max = 500) String summary,
            List<@NotBlank String> content,
            @Size(max = 500) String image) {
    }

    public record UserRow(Long id, String name, String email, Role role, String status, LocalDate joined,
                          long joinedCount, long createdCount, long groupCount, long lastActiveDays) {
    }

    /** password: bắt buộc khi tạo; khi sửa để trống nghĩa là giữ nguyên. */
    public record UserInput(
            @NotBlank @Size(min = 2, max = 120) String name,
            @NotBlank @Email @Size(max = 255) String email,
            @NotNull Role role,
            String password) {
    }
}
