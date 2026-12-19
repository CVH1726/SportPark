package com.sportpark.news;

import com.sportpark.common.PublishStatus;
import com.sportpark.common.web.ApiException;
import com.sportpark.common.web.PageResponse;
import com.sportpark.common.web.QueryParams;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** Đọc tin tức cho khách: chỉ bài VISIBLE, mới nhất trước. */
@Service
@Transactional(readOnly = true)
public class NewsService {

    private final NewsRepository newsRepository;

    public NewsService(NewsRepository newsRepository) {
        this.newsRepository = newsRepository;
    }

    public PageResponse<NewsSummaryDto> list(String category, String q, Integer page, Integer size) {
        String categoryFilter = QueryParams.text(category);
        String keyword = QueryParams.text(q);

        Specification<News> spec = (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            ps.add(cb.equal(root.get("status"), PublishStatus.VISIBLE));
            if (categoryFilter != null) {
                ps.add(cb.equal(cb.lower(root.<String>get("category")), categoryFilter.toLowerCase()));
            }
            if (keyword != null) {
                String pattern = QueryParams.likePattern(keyword);
                ps.add(cb.or(
                        cb.like(cb.lower(root.<String>get("title")), pattern, '\\'),
                        cb.like(cb.lower(root.<String>get("summary")), pattern, '\\')));
            }
            return cb.and(ps.toArray(Predicate[]::new));
        };

        // Cùng ngày đăng thì bài tạo sau (id lớn hơn) đứng trước
        Sort sort = Sort.by(Sort.Direction.DESC, "publishedOn").and(Sort.by(Sort.Direction.DESC, "id"));
        return PageResponse.of(newsRepository.findAll(spec, QueryParams.page(page, size, sort))
                .map(NewsSummaryDto::from));
    }

    public NewsDetailDto get(Long id) {
        News news = newsRepository.findByIdAndStatus(id, PublishStatus.VISIBLE)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy bài viết."));
        return NewsDetailDto.from(news);
    }
}
