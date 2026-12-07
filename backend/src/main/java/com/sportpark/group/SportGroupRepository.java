package com.sportpark.group;

import com.sportpark.common.PublishStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SportGroupRepository extends JpaRepository<SportGroup, Long> {

    /** "Nhóm bạn đã tạo". */
    List<SportGroup> findByLeaderIdOrderByCreatedAtDesc(Long leaderId);

    List<SportGroup> findByStatusOrderByNameAsc(PublishStatus status);
}
