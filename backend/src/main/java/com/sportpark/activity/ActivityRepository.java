package com.sportpark.activity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    /** "Hoạt động bạn đã tạo". */
    List<Activity> findByOrganizerIdOrderByStartTimeDesc(Long organizerId);

    /** Tab "Hoạt động" của nhóm: các hoạt động trong khoảng thời gian (ví dụ 7 ngày tới). */
    List<Activity> findByGroupIdAndStatusAndStartTimeBetweenOrderByStartTimeAsc(
            Long groupId, ActivityStatus status, Instant from, Instant to);
}
