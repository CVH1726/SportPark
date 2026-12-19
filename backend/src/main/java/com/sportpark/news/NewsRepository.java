package com.sportpark.news;

import com.sportpark.common.PublishStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NewsRepository extends JpaRepository<News, Long> {

    List<News> findByStatusOrderByPublishedOnDesc(PublishStatus status);

    Optional<News> findByIdAndStatus(Long id, PublishStatus status);
}
