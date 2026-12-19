package com.sportpark.activity;

import com.sportpark.common.Labels;
import com.sportpark.sport.SportDto;

import java.time.Instant;

/**
 * Hoạt động trả cho khách. Không có email/điện thoại của người tổ chức (chỉ tên hiển thị).
 * Thời điểm là UTC (ISO-8601); frontend đổi sang giờ Việt Nam khi hiển thị.
 * currentParticipants = số đăng ký đã được duyệt (APPROVED).
 */
public record ActivityDto(
        Long id,
        String title,
        SportDto sport,
        ParkRef park,
        GroupRef group,
        String meetingPoint,
        String organizerName,
        String organizerLabel,
        Instant startTime,
        Instant endTime,
        String scheduleText,
        int costAmount,
        String level,
        String levelLabel,
        int currentParticipants,
        int maxParticipants,
        boolean full,
        boolean registrationOpen,
        String equipmentNote,
        String description,
        String imageUrl,
        String status) {

    public record ParkRef(String slug, String name, String district, String ward, String address) {
    }

    public record GroupRef(Long id, String name) {
    }

    public static ActivityDto from(Activity a, long approvedCount) {
        int current = (int) Math.min(approvedCount, Integer.MAX_VALUE);
        return new ActivityDto(
                a.getId(),
                a.getTitle(),
                SportDto.from(a.getSport()),
                new ParkRef(a.getPark().getSlug(), a.getPark().getName(), a.getPark().getDistrict(),
                        a.getPark().getWard(), a.getPark().getAddress()),
                a.getGroup() == null ? null : new GroupRef(a.getGroup().getId(), a.getGroup().getName()),
                a.getMeetingPoint(),
                a.getOrganizer().getFullName(),
                a.getOrganizerLabel(),
                a.getStartTime(),
                a.getEndTime(),
                a.getScheduleText(),
                a.getCostAmount(),
                a.getLevel().name(),
                Labels.level(a.getLevel()),
                current,
                a.getMaxParticipants(),
                current >= a.getMaxParticipants(),
                a.isRegistrationOpen(),
                a.getEquipmentNote(),
                a.getDescription(),
                a.getImageUrl(),
                a.getStatus().name());
    }
}
