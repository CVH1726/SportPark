package com.sportpark.activity;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    /** "Hoạt động bạn đã tạo". */
    List<Activity> findByOrganizerIdOrderByStartTimeDesc(Long organizerId);

    /** Tab "Hoạt động" của nhóm: các hoạt động trong khoảng thời gian (ví dụ 7 ngày tới). */
    List<Activity> findByGroupIdAndStatusAndStartTimeBetweenOrderByStartTimeAsc(
            Long groupId, ActivityStatus status, Instant from, Instant to);

    /** Danh sách công khai; nạp sẵn môn, công viên, người tổ chức, nhóm để tránh truy vấn thừa. */
    @EntityGraph(attributePaths = {"sport", "park", "organizer", "group"})
    List<Activity> findByStatusOrderByStartTimeAscIdAsc(ActivityStatus status);

    /** Hoạt động hiển thị mà công viên đã có tọa độ: nguồn dữ liệu cho marker bản đồ. */
    @EntityGraph(attributePaths = {"sport", "park", "organizer", "group"})
    List<Activity> findByStatusAndParkLatitudeIsNotNullAndParkLongitudeIsNotNullOrderByStartTimeAscIdAsc(
            ActivityStatus status);

    /** Chi tiết một hoạt động kèm các quan hệ cần hiển thị. */
    @EntityGraph(attributePaths = {"sport", "park", "organizer", "group"})
    Optional<Activity> findWithDetailsById(Long id);
}
