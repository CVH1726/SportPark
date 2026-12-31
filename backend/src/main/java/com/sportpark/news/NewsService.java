package com.sportpark.news;

import com.sportpark.common.web.PageResponse;
import com.sportpark.common.web.QueryParams;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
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

    public PageResponse<NewsSummaryDto> list(String category, String keyword, Pageable pageable) {
        Specification<News> spec = (root, query, cb) -> {
            jakarta.persistence.criteria.Predicate condition = cb.equal(root.get("status"), PublishStatus.VISIBLE);
            if (category != null) {
                condition = cb.and(condition, cb.equal(root.get("category"), category));
            }
            if (keyword != null) {
                String pattern = QueryParams.likePattern(keyword);
                condition = cb.and(condition, cb.or(
                        cb.like(QueryParams.unaccent(cb, root.<String>get("title")), pattern, '\\'),
                        cb.like(QueryParams.unaccent(cb, root.<String>get("summary")), pattern, '\\'),
                        cb.like(QueryParams.unaccent(cb, root.<String>get("category")), pattern, '\\')));
            }
            return condition;
        };
        return PageResponse.of(newsRepository.findAll(spec, pageable).map(NewsSummaryDto::from));
    }

    public NewsDetailDto get(Long id) {
        return newsRepository.findByIdAndStatus(id, PublishStatus.VISIBLE)
                .map(NewsDetailDto::from)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy bài viết."));
    }
}
