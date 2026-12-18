package com.sportpark.common;

/** Nhãn tiếng Việt cho các enum, khớp với chữ frontend đang hiển thị. */
public final class Labels {

    private Labels() {
    }

    public static String level(SkillLevel level) {
        if (level == null) {
            return null;
        }
        return switch (level) {
            case BEGINNER -> "Người mới";
            case INTERMEDIATE -> "Trung bình";
            case ADVANCED -> "Nâng cao";
            case ALL_LEVELS -> "Mọi trình độ";
        };
    }
}
