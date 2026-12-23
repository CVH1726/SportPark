package com.sportpark.activity;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ActivityRepository extends JpaRepository<Activity, Long>, JpaSpecificationExecutor<Activity> {

    /** Khóa dòng hoạt động để hai người không cùng lấy chỗ cuối cùng. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Activity a where a.id = :id")
    Optional<Activity> lockById(@Param("id") Long id);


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
