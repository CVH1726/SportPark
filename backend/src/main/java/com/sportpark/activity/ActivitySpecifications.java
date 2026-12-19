package com.sportpark.activity;

import com.sportpark.common.SkillLevel;
import com.sportpark.common.web.QueryParams;
import com.sportpark.park.Park;
import com.sportpark.sport.Sport;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/** Chuyển ActivityFilter thành điều kiện truy vấn. Khách chỉ thấy hoạt động VISIBLE. */
public final class ActivitySpecifications {

    /** Giờ hiển thị và giờ lọc của hệ thống: giờ Việt Nam (CSDL lưu UTC). */
    public static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private ActivitySpecifications() {
    }

    public static Specification<Activity> publicSearch(ActivityFilter f) {
        return (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            Join<Activity, Park> park = root.join("park");
            Join<Activity, Sport> sport = root.join("sport");

            ps.add(cb.equal(root.get("status"), ActivityStatus.VISIBLE));

            if (f.keyword() != null) {
                String pattern = QueryParams.likePattern(f.keyword());
                ps.add(cb.or(
                        cb.like(cb.lower(root.<String>get("title")), pattern, '\\'),
                        cb.like(cb.lower(park.<String>get("name")), pattern, '\\'),
                        cb.like(cb.lower(sport.<String>get("name")), pattern, '\\'),
                        cb.like(cb.lower(sport.<String>get("code")), pattern, '\\')));
            }
            if (!f.sports().isEmpty()) {
                ps.add(sport.<String>get("code").in(f.sports()));
            }
            if (!f.parks().isEmpty()) {
                ps.add(park.<String>get("slug").in(f.parks()));
            }
            if (f.district() != null) {
                ps.add(cb.equal(cb.lower(park.<String>get("district")), f.district().toLowerCase()));
            }
            if (f.level() != null) {
                // Hoạt động "mọi trình độ" phù hợp với bất kỳ trình độ nào (giống bộ lọc ở frontend)
                ps.add(root.get("level").in(f.level(), SkillLevel.ALL_LEVELS));
            }
            if (f.minCost() != null) {
                ps.add(cb.greaterThanOrEqualTo(root.<Integer>get("costAmount"), f.minCost()));
            }
            if (f.maxCost() != null) {
                ps.add(cb.lessThanOrEqualTo(root.<Integer>get("costAmount"), f.maxCost()));
            }
            if (f.minPeople() != null) {
                ps.add(cb.greaterThanOrEqualTo(root.<Integer>get("maxParticipants"), f.minPeople()));
            }
            if (f.maxPeople() != null) {
                ps.add(cb.lessThanOrEqualTo(root.<Integer>get("maxParticipants"), f.maxPeople()));
            }
            if (f.from() != null) {
                ps.add(cb.greaterThanOrEqualTo(root.<Instant>get("startTime"),
                        f.from().atStartOfDay(ZONE).toInstant()));
            }
            if (f.to() != null) {
                // "đến ngày X" gồm cả ngày X, nên cận trên là 00:00 của ngày kế tiếp (loại trừ)
                ps.add(cb.lessThan(root.<Instant>get("startTime"),
                        f.to().plusDays(1).atStartOfDay(ZONE).toInstant()));
            }
            if (f.upcomingOnly()) {
                ps.add(cb.greaterThanOrEqualTo(root.<Instant>get("endTime"), Instant.now()));
            }
            if (f.timeFrom() != null) {
                ps.add(cb.greaterThanOrEqualTo(timeOfDay(cb, root.<Instant>get("startTime")), f.timeFrom()));
            }
            if (f.timeTo() != null && !f.timeTo().equals("24:00")) {
                ps.add(cb.lessThanOrEqualTo(timeOfDay(cb, root.<Instant>get("endTime")), f.timeTo()));
            }
            return cb.and(ps.toArray(Predicate[]::new));
        };
    }

    /** Hoạt động có công viên đã có tọa độ (điều kiện để đặt marker lên bản đồ). */
    public static Specification<Activity> parkHasCoordinates() {
        return (root, query, cb) -> {
            Join<Activity, Park> park = root.join("park");
            return cb.and(cb.isNotNull(park.get("latitude")), cb.isNotNull(park.get("longitude")));
        };
    }

    /**
     * Giờ trong ngày theo giờ Việt Nam dưới dạng chuỗi "HH:mm" (SQL: to_char(timezone('Asia/Ho_Chi_Minh', ts), 'HH24:MI')).
     * Chuỗi HH:mm có đệm số 0 nên so sánh chuỗi cho cùng kết quả với so sánh giờ.
     */
    private static Expression<String> timeOfDay(CriteriaBuilder cb, Expression<Instant> timestamp) {
        Expression<LocalDateTime> local = cb.function("timezone", LocalDateTime.class,
                cb.literal(ZONE.getId()), timestamp);
        return cb.function("to_char", String.class, local, cb.literal("HH24:MI"));
    }
}
