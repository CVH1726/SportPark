package com.sportpark.park;

import com.sportpark.common.PublishStatus;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

public interface ParkRepository extends JpaRepository<Park, Long>, JpaSpecificationExecutor<Park> {

    Optional<Park> findBySlug(String slug);

    List<Park> findByStatusOrderByNameAsc(PublishStatus status);

    /** Danh sách công khai có lọc: nạp luôn môn thể thao và tiện ích để không phát sinh truy vấn thừa cho mỗi công viên. */
    @Override
    @EntityGraph(attributePaths = {"sports", "facilities"})
    List<Park> findAll(Specification<Park> spec, Sort sort);

    @EntityGraph(attributePaths = {"sports", "facilities"})
    Optional<Park> findBySlugAndStatus(String slug, PublishStatus status);
}
