package com.sportpark.activity;

import com.sportpark.common.SkillLevel;
import com.sportpark.common.web.ApiException;
import com.sportpark.common.web.QueryParams;

import java.time.LocalDate;
import java.util.List;

/**
 * Bộ lọc hoạt động công khai, dùng chung cho danh sách hoạt động và bản đồ (hai màn hình có cùng ý nghĩa bộ lọc).
 * Các trường null/rỗng nghĩa là "không lọc".
 *
 * @param keyword   từ khóa trong tên hoạt động, tên công viên hoặc tên môn
 * @param sports    mã môn (OR giữa các môn)
 * @param parks     slug công viên (OR)
 * @param district  quận/huyện của công viên
 * @param level     trình độ; hoạt động "mọi trình độ" luôn khớp
 * @param minCost   chi phí tối thiểu (đồng)
 * @param maxCost   chi phí tối đa (đồng)
 * @param from      từ ngày (tính theo giờ Việt Nam), bao gồm
 * @param to        đến ngày, bao gồm
 * @param timeFrom  giờ bắt đầu của hoạt động phải >= giá trị này (HH:mm)
 * @param timeTo    giờ kết thúc của hoạt động phải <= giá trị này (HH:mm; 24:00 = không giới hạn)
 * @param minPeople số người tối đa của hoạt động phải >= giá trị này
 * @param maxPeople số người tối đa của hoạt động phải <= giá trị này
 * @param upcomingOnly chỉ lấy hoạt động chưa kết thúc
 */
public record ActivityFilter(
        String keyword,
        List<String> sports,
        List<String> parks,
        String district,
        SkillLevel level,
        Integer minCost,
        Integer maxCost,
        LocalDate from,
        LocalDate to,
        String timeFrom,
        String timeTo,
        Integer minPeople,
        Integer maxPeople,
        boolean upcomingOnly) {

    /** Chuẩn hóa và kiểm tra tham số thô từ URL; tham số sai trả 400. */
    public static ActivityFilter of(String q, List<String> sports, List<String> parks, String district, String level,
                                    Integer minCost, Integer maxCost, String from, String to,
                                    String timeFrom, String timeTo, Integer minPeople, Integer maxPeople,
                                    boolean upcoming) {
        LocalDate fromDate = QueryParams.date("from", from);
        LocalDate toDate = QueryParams.date("to", to);
        if (fromDate != null && toDate != null && toDate.isBefore(fromDate)) {
            throw ApiException.badRequest("Ngày 'to' không được trước ngày 'from'.");
        }
        if ((minCost != null && minCost < 0) || (maxCost != null && maxCost < 0)) {
            throw ApiException.badRequest("Chi phí không được âm.");
        }
        if ((minPeople != null && minPeople < 0) || (maxPeople != null && maxPeople < 0)) {
            throw ApiException.badRequest("Số người không được âm.");
        }
        return new ActivityFilter(
                QueryParams.text(q),
                QueryParams.list(sports),
                QueryParams.list(parks),
                QueryParams.text(district),
                QueryParams.level(level),
                minCost, maxCost,
                fromDate, toDate,
                QueryParams.time("timeFrom", timeFrom),
                QueryParams.time("timeTo", timeTo),
                minPeople, maxPeople,
                upcoming);
    }
}
