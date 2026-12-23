package com.sportpark.activity;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ActivityRegistrationRepository extends JpaRepository<ActivityRegistration, Long> {

    /** Số người tham gia = số đăng ký APPROVED (không lưu số đếm cứng trong bảng activities). */
    long countByActivityIdAndStatus(Long activityId, RegistrationStatus status);

    Optional<ActivityRegistration> findByActivityIdAndUserId(Long activityId, Long userId);

    @EntityGraph(attributePaths = "user")
    List<ActivityRegistration> findByActivityIdAndStatusOrderByCreatedAtAsc(Long activityId, RegistrationStatus status);

    @EntityGraph(attributePaths = {"activity", "activity.sport", "activity.park", "activity.organizer", "activity.group"})
    List<ActivityRegistration> findByUserIdOrderByCreatedAtDesc(Long userId);

    /** "Hoạt động bạn đã đăng ký". */
    List<ActivityRegistration> findByUserIdAndStatus(Long userId, RegistrationStatus status);

    /** Số người đã được duyệt của nhiều hoạt động trong một truy vấn (hoạt động không có ai sẽ vắng mặt trong kết quả). */
    @Query("""
            select r.activity.id as activityId, count(r) as total
            from ActivityRegistration r
            where r.activity.id in :activityIds
              and r.status = com.sportpark.activity.RegistrationStatus.APPROVED
            group by r.activity.id
            """)
    List<ApprovedCount> countApprovedByActivityIds(@Param("activityIds") Collection<Long> activityIds);

    interface ApprovedCount {
        Long getActivityId();

        Long getTotal();
    }
}
