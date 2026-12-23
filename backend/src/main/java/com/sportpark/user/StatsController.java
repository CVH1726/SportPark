package com.sportpark.user;

import com.sportpark.activity.*;
import com.sportpark.security.AppUserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Số liệu cho trang Tài khoản: hoạt động đã tham gia (đã kết thúc) và đã tạo trong 12 tháng qua. */
@RestController
public class StatsController {

    public record Joined(Long activityId, String title, String sport, String park, LocalDate date, int costAmount) {
    }

    public record Stats(List<Joined> joined, List<LocalDate> created) {
    }

    private final ActivityRegistrationRepository registrations;
    private final ActivityRepository activities;

    public StatsController(ActivityRegistrationRepository registrations, ActivityRepository activities) {
        this.registrations = registrations;
        this.activities = activities;
    }

    @GetMapping("/api/me/stats")
    @Transactional(readOnly = true)
    public Stats stats(@AuthenticationPrincipal AppUserPrincipal me) {
        Instant now = Instant.now();
        Instant since = now.minus(Duration.ofDays(365));
        List<Joined> joined = registrations.findByUserIdOrderByCreatedAtDesc(me.id()).stream()
                .filter(r -> r.getStatus() == RegistrationStatus.APPROVED)
                .map(ActivityRegistration::getActivity)
                .filter(a -> a.getStatus() != ActivityStatus.CANCELLED && !a.getOrganizer().getId().equals(me.id()))
                .filter(a -> a.getEndTime().isBefore(now) && a.getStartTime().isAfter(since))
                .map(a -> new Joined(a.getId(), a.getTitle(), a.getSport().getCode(), a.getPark().getName(),
                        date(a.getStartTime()), a.getCostAmount()))
                .toList();
        List<LocalDate> created = activities.findByOrganizerIdOrderByStartTimeDesc(me.id()).stream()
                .filter(a -> a.getStatus() != ActivityStatus.CANCELLED && a.getCreatedAt().isAfter(since))
                .map(a -> date(a.getCreatedAt()))
                .toList();
        return new Stats(joined, created);
    }

    private static LocalDate date(Instant instant) {
        return instant.atZone(ActivitySpecifications.ZONE).toLocalDate();
    }
}
