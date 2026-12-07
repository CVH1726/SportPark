package com.sportpark.activity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ActivityRegistrationRepository extends JpaRepository<ActivityRegistration, Long> {

    /** Số người tham gia = số đăng ký APPROVED (không lưu số đếm cứng trong bảng activities). */
    long countByActivityIdAndStatus(Long activityId, RegistrationStatus status);

    Optional<ActivityRegistration> findByActivityIdAndUserId(Long activityId, Long userId);

    /** "Hoạt động bạn đã đăng ký". */
    List<ActivityRegistration> findByUserIdAndStatus(Long userId, RegistrationStatus status);
}
