package com.sportpark.news;

import com.sportpark.common.web.PageResponse;
import com.sportpark.common.web.QueryParams;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** API công khai (không cần đăng nhập) về tin tức. Chỉ có GET. */
@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsService newsService;

    public NewsController(NewsService newsService) {
        this.newsService = newsService;
    }

    /** GET /api/news: toàn bộ bài đang hiển thị, mới nhất trước (không kèm nội dung bài). */
    @GetMapping
    public PageResponse<NewsSummaryDto> list(@RequestParam(required = false) String category,
                                             @RequestParam(required = false) String q,
                                             @RequestParam(required = false) Integer page,
                                             @RequestParam(required = false) Integer size) {
        Sort sort = Sort.by(Sort.Direction.DESC, "publishedOn", "id");
        return newsService.list(QueryParams.text(category), QueryParams.text(q), QueryParams.page(page, size, sort));
    }

    /** GET /api/news/{id}: bài đầy đủ kèm các đoạn nội dung. */
    @GetMapping("/{id}")
    public NewsDetailDto get(@PathVariable Long id) {
        return newsService.get(id);
    }
}
