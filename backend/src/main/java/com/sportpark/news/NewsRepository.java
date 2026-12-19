package com.sportpark.news;

import com.sportpark.common.PublishStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface NewsRepository extends JpaRepository<News, Long>, JpaSpecificationExecutor<News> {

    List<News> findByStatusOrderByPublishedOnDesc(PublishStatus status);

    Optional<News> findByIdAndStatus(Long id, PublishStatus status);
}
