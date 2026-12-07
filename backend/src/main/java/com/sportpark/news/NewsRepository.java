package com.sportpark.news;

import com.sportpark.common.PublishStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NewsRepository extends JpaRepository<News, Long> {

    List<News> findByStatusOrderByPublishedOnDesc(PublishStatus status);
}
