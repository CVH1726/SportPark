package com.sportpark.common.web;

import com.sportpark.common.SkillLevel;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Đọc và kiểm tra tham số truy vấn của các API công khai. Giá trị sai trả 400 kèm thông báo tiếng Việt
 * (thay vì để lỗi chuyển kiểu của Spring trả thông báo khó hiểu hoặc lỗi 500).
 */
public final class QueryParams {

    public static final int DEFAULT_PAGE_SIZE = 12;
    public static final int MAX_PAGE_SIZE = 100;

    /** HH:mm từ 00:00 đến 23:59, hoặc 24:00 (nghĩa là "hết ngày"). */
    private static final Pattern TIME = Pattern.compile("^(?:[01]\\d|2[0-3]):[0-5]\\d$|^24:00$");

    private QueryParams() {
    }

    /** Cắt khoảng trắng; chuỗi rỗng coi như không truyền. */
    public static String text(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /** Loại phần tử rỗng/trùng của tham số lặp (?sport=a&sport=b hoặc ?sport=a,b). Không bao giờ trả null. */
    public static List<String> list(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream().map(QueryParams::text).filter(v -> v != null).distinct().toList();
    }

    public static SkillLevel level(String value) {
        String text = text(value);
        if (text == null) {
            return null;
        }
        try {
            return SkillLevel.valueOf(text.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw ApiException.badRequest("Trình độ không hợp lệ. Giá trị cho phép: BEGINNER, INTERMEDIATE, ADVANCED, ALL_LEVELS.");
        }
    }

    /** Ngày dạng yyyy-MM-dd. */
    public static LocalDate date(String field, String value) {
        String text = text(value);
        if (text == null) {
            return null;
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            throw ApiException.badRequest("Tham số '" + field + "' phải có dạng yyyy-MM-dd, ví dụ 2026-11-24.");
        }
    }

    /** Giờ dạng HH:mm (24:00 được chấp nhận). */
    public static String time(String field, String value) {
        String text = text(value);
        if (text == null) {
            return null;
        }
        if (!TIME.matcher(text).matches()) {
            throw ApiException.badRequest("Tham số '" + field + "' phải có dạng HH:mm, ví dụ 18:30.");
        }
        return text;
    }

    public static Pageable page(Integer page, Integer size, Sort sort) {
        int p = page == null ? 0 : page;
        int s = size == null ? DEFAULT_PAGE_SIZE : size;
        if (p < 0) {
            throw ApiException.badRequest("Tham số 'page' phải từ 0 trở lên.");
        }
        if (s < 1 || s > MAX_PAGE_SIZE) {
            throw ApiException.badRequest("Tham số 'size' phải từ 1 đến " + MAX_PAGE_SIZE + ".");
        }
        return PageRequest.of(p, s, sort);
    }

    public static Sort.Direction direction(String order) {
        String text = text(order);
        if (text == null || text.equalsIgnoreCase("asc")) {
            return Sort.Direction.ASC;
        }
        if (text.equalsIgnoreCase("desc")) {
            return Sort.Direction.DESC;
        }
        throw ApiException.badRequest("Tham số 'order' chỉ nhận 'asc' hoặc 'desc'.");
    }

    /**
     * Mẫu cho LIKE "chứa từ khóa" không phân biệt hoa thường; ký tự đặc biệt của LIKE (% _ \) được thoát
     * để người dùng gõ "50%" không bị hiểu là ký tự đại diện. Dùng cùng ký tự thoát '\\'.
     * Không phân biệt dấu tiếng Việt: cột so sánh cần được bọc bằng {@link #unaccent}.
     */
    public static String stripAccents(String text) {
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd');
    }

    /** lower + unaccent (extension của PostgreSQL) cho một cột chuỗi. */
    public static Expression<String> unaccent(CriteriaBuilder cb, Expression<String> column) {
        return cb.function("unaccent", String.class, cb.lower(column));
    }

    public static String likePattern(String keyword) {
        String escaped = stripAccents(keyword)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
