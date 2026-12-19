package com.sportpark.map;

import com.sportpark.activity.Activity;
import com.sportpark.common.Labels;

import java.time.Instant;

/**
 * Một điểm trên bản đồ = một hoạt động đặt tại tọa độ công viên của nó. Nhiều hoạt động cùng công viên sẽ
 * có cùng latitude/longitude; frontend nên gom nhóm (cluster) hoặc xê dịch nhẹ để các marker không đè lên nhau.
 */
public record MapMarkerDto(
        Long activityId,
        String title,
        String sportCode,
        String sportName,
        String icon,
        String color,
        String parkSlug,
        String parkName,
        String district,
        String address,
        double latitude,
        double longitude,
        Instant startTime,
        Instant endTime,
        String scheduleText,
        int costAmount,
        String level,
        String levelLabel,
        int currentParticipants,
        int maxParticipants) {

    public static MapMarkerDto from(Activity a, long approvedCount) {
        return new MapMarkerDto(
                a.getId(),
                a.getTitle(),
                a.getSport().getCode(),
                a.getSport().getName(),
                a.getSport().getIcon(),
                a.getSport().getColor(),
                a.getPark().getSlug(),
                a.getPark().getName(),
                a.getPark().getDistrict(),
                a.getPark().getAddress(),
                a.getPark().getLatitude(),
                a.getPark().getLongitude(),
                a.getStartTime(),
                a.getEndTime(),
                a.getScheduleText(),
                a.getCostAmount(),
                a.getLevel().name(),
                Labels.level(a.getLevel()),
                (int) Math.min(approvedCount, Integer.MAX_VALUE),
                a.getMaxParticipants());
    }
}
