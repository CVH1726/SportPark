package com.sportpark.park;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.sportpark.common.PublishStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParkRepository extends JpaRepository<Park, Long>, JpaSpecificationExecutor<Park> {

    Optional<Park> findBySlug(String slug);

    /** Danh sách công khai: nạp luôn môn thể thao và tiện ích để không phát sinh truy vấn thừa cho mỗi công viên. */
    @EntityGraph(attributePaths = {"sports", "facilities"})
    List<Park> findByStatusOrderByNameAsc(PublishStatus status);

    @EntityGraph(attributePaths = {"sports", "facilities"})
    Optional<Park> findBySlugAndStatus(String slug, PublishStatus status);
}
