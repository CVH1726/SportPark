package com.sportpark.news;

import java.time.LocalDate;
import java.util.List;

/** Bài viết đầy đủ; paragraphs là các đoạn nội dung theo thứ tự. */
public record NewsDetailDto(Long id, String category, String title, String summary, String imageUrl,
                            LocalDate publishedOn, List<String> paragraphs) {

    public static NewsDetailDto from(News news) {
        return new NewsDetailDto(news.getId(), news.getCategory(), news.getTitle(), news.getSummary(),
                news.getImageUrl(), news.getPublishedOn(), List.copyOf(news.getParagraphs()));
    }
}
