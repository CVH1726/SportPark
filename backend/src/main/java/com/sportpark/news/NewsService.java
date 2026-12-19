package com.sportpark.news;

import com.sportpark.common.PublishStatus;
import com.sportpark.common.web.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Đọc tin tức cho khách: chỉ bài VISIBLE, mới nhất trước. */
@Service
@Transactional(readOnly = true)
public class NewsService {

    private final NewsRepository newsRepository;

    public NewsService(NewsRepository newsRepository) {
        this.newsRepository = newsRepository;
    }

    public List<NewsSummaryDto> list() {
        return newsRepository.findByStatusOrderByPublishedOnDesc(PublishStatus.VISIBLE).stream()
                .map(NewsSummaryDto::from)
                .toList();
    }

    public NewsDetailDto get(Long id) {
        return newsRepository.findByIdAndStatus(id, PublishStatus.VISIBLE)
                .map(NewsDetailDto::from)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy bài viết."));
    }
}
