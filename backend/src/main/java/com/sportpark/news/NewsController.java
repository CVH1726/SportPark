package com.sportpark.news;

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
    public List<NewsSummaryDto> list() {
        return newsService.list();
    }

    /** GET /api/news/{id}: bài đầy đủ kèm các đoạn nội dung. */
    @GetMapping("/{id}")
    public NewsDetailDto get(@PathVariable Long id) {
        return newsService.get(id);
    }
}
