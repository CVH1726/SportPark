package com.sportpark.park;

import com.sportpark.common.PublishStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParkRepository extends JpaRepository<Park, Long> {

    Optional<Park> findBySlug(String slug);

    List<Park> findByStatusOrderByNameAsc(PublishStatus status);
}
