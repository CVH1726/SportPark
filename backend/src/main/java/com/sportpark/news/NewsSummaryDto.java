package com.sportpark.news;

import java.time.LocalDate;

/** Bản tin rút gọn cho danh sách (trang chủ, news.html); không kèm nội dung các đoạn. */
public record NewsSummaryDto(Long id, String category, String title, String summary, String imageUrl,
                             LocalDate publishedOn) {

    public static NewsSummaryDto from(News news) {
        return new NewsSummaryDto(news.getId(), news.getCategory(), news.getTitle(), news.getSummary(),
                news.getImageUrl(), news.getPublishedOn());
    }
}
