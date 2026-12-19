package com.sportpark.activity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ActivityRepository extends JpaRepository<Activity, Long>, JpaSpecificationExecutor<Activity> {

    /** "Hoạt động bạn đã tạo". */
    List<Activity> findByOrganizerIdOrderByStartTimeDesc(Long organizerId);

    /** Tab "Hoạt động" của nhóm: các hoạt động trong khoảng thời gian (ví dụ 7 ngày tới). */
    List<Activity> findByGroupIdAndStatusAndStartTimeBetweenOrderByStartTimeAsc(
            Long groupId, ActivityStatus status, Instant from, Instant to);

    /** Danh sách công khai có lọc và phân trang; nạp sẵn môn, công viên, người tổ chức, nhóm (tránh N+1). */
    @Override
    @EntityGraph(attributePaths = {"sport", "park", "organizer", "group"})
    Page<Activity> findAll(Specification<Activity> spec, Pageable pageable);

    /** Chi tiết một hoạt động kèm các quan hệ cần hiển thị. */
    @EntityGraph(attributePaths = {"sport", "park", "organizer", "group"})
    Optional<Activity> findWithDetailsById(Long id);
}
