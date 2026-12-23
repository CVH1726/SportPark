package com.sportpark.activity;

import com.sportpark.common.SkillLevel;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Dữ liệu client gửi lên cho các thao tác ghi về hoạt động. Ngày giờ tính theo giờ Việt Nam. */
public final class ActivityRequests {

    private ActivityRequests() {
    }

    public record Create(
            @NotBlank(message = "Vui lòng nhập tên hoạt động.") @Size(max = 200) String title,
            @NotBlank(message = "Vui lòng chọn môn thể thao.") String sport,
            String park,
            Long groupId,
            @NotNull(message = "Vui lòng chọn ngày.") LocalDate date,
            @NotNull(message = "Vui lòng chọn giờ bắt đầu.") LocalTime startTime,
            @NotNull(message = "Vui lòng chọn giờ kết thúc.") LocalTime endTime,
            @Min(2) @Max(500) int maxParticipants,
            @Min(0) @Max(10_000_000) int costAmount,
            SkillLevel level,
            @Size(max = 2000) String description,
            @Size(max = 255) String meetingPoint) {
    }

    /** Trường null nghĩa là giữ nguyên. */
    public record Update(
            @Size(min = 1, max = 200) String title,
            @Min(2) @Max(500) Integer maxParticipants,
            @Min(0) @Max(10_000_000) Integer costAmount,
            SkillLevel level,
            @Size(max = 2000) String description,
            Boolean registrationOpen) {
    }

    public record Decision(@NotEmpty List<Long> ids, boolean approve) {
    }

    public record Removal(@NotEmpty List<Long> ids) {
    }
}
