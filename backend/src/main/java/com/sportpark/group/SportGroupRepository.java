package com.sportpark.group;

import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import com.sportpark.common.PublishStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SportGroupRepository extends JpaRepository<SportGroup, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from SportGroup g where g.id = :id")
    Optional<SportGroup> lockById(@Param("id") Long id);

    /** "Nhóm bạn đã tạo". */
    List<SportGroup> findByLeaderIdOrderByCreatedAtDesc(Long leaderId);

    List<SportGroup> findByStatusOrderByNameAsc(PublishStatus status);
}
