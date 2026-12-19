package com.sportpark.park;

import com.sportpark.sport.Sport;
import com.sportpark.sport.SportDto;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * Công viên trả cho khách. distanceKm chỉ có khi người gọi truyền lat/lng (khoảng cách phụ thuộc vị trí
 * người dùng nên không lưu trong CSDL). crowdLevel là mã enum (QUIET/MODERATE/CROWDED), crowdLabel là chữ hiển thị.
 */
public record ParkDto(
        String slug,
        String name,
        String district,
        String ward,
        String address,
        String openHours,
        String areaSize,
        String crowdLevel,
        String crowdLabel,
        BigDecimal rating,
        String description,
        String imageUrl,
        Double latitude,
        Double longitude,
        Double distanceKm,
        List<SportDto> sports,
        List<String> facilities) {

    public static ParkDto from(Park park, Double distanceKm) {
        return new ParkDto(
                park.getSlug(),
                park.getName(),
                park.getDistrict(),
                park.getWard(),
                park.getAddress(),
                park.getOpenHours(),
                park.getAreaSize(),
                park.getCrowdLevel() == null ? null : park.getCrowdLevel().name(),
                crowdLabel(park.getCrowdLevel()),
                park.getRating(),
                park.getDescription(),
                park.getImageUrl(),
                park.getLatitude(),
                park.getLongitude(),
                distanceKm,
                park.getSports().stream().sorted(Comparator.comparing(Sport::getId)).map(SportDto::from).toList(),
                List.copyOf(park.getFacilities()));
    }

    private static String crowdLabel(CrowdLevel level) {
        if (level == null) {
            return null;
        }
        return switch (level) {
            case QUIET -> "Thoáng đãng";
            case MODERATE -> "Trung bình";
            case CROWDED -> "Đông đúc";
        };
    }
}
