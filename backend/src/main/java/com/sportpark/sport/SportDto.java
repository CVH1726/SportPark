package com.sportpark.sport;

/** Môn thể thao như frontend dùng: code là khóa lọc (ví dụ "cầu lông"), icon là class Font Awesome. */
public record SportDto(String code, String name, String icon, String color) {

    public static SportDto from(Sport sport) {
        return new SportDto(sport.getCode(), sport.getName(), sport.getIcon(), sport.getColor());
    }
}
