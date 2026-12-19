package com.sportpark.news;

import com.sportpark.common.web.PageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** API công khai (không cần đăng nhập) về tin tức. Chỉ có GET. */
@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsService newsService;

    public NewsController(NewsService newsService) {
        this.newsService = newsService;
    }

    /** GET /api/news?category=&q=&page=&size= (mới nhất trước). Trang chủ lấy 3 bài mới nhất bằng ?size=3. */
    @GetMapping
    public PageResponse<NewsSummaryDto> list(@RequestParam(required = false) String category,
                                             @RequestParam(required = false) String q,
                                             @RequestParam(required = false) Integer page,
                                             @RequestParam(required = false) Integer size) {
        return newsService.list(category, q, page, size);
    }

    /** GET /api/news/{id} */
    @GetMapping("/{id}")
    public NewsDetailDto get(@PathVariable Long id) {
        return newsService.get(id);
    }
}
