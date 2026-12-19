package com.sportpark.activity;

import com.sportpark.common.web.ApiException;
import com.sportpark.common.web.PageResponse;
import com.sportpark.common.web.QueryParams;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/** Đọc hoạt động cho khách. Chuyển sang DTO trong transaction vì open-in-view đang tắt. */
@Service
@Transactional(readOnly = true)
public class ActivityService {

    /** Khóa sắp xếp cho phép -> thuộc tính của entity (không cho sắp xếp theo thuộc tính tùy ý). */
    private static final Map<String, String> SORTABLE = Map.of(
            "startTime", "startTime",
            "cost", "costAmount",
            "title", "title",
            "maxParticipants", "maxParticipants");

    private final ActivityRepository activityRepository;
    private final ActivityRegistrationRepository registrationRepository;

    public ActivityService(ActivityRepository activityRepository,
                           ActivityRegistrationRepository registrationRepository) {
        this.activityRepository = activityRepository;
        this.registrationRepository = registrationRepository;
    }

    public PageResponse<ActivityDto> search(ActivityFilter filter, String sort, String order, Integer page, Integer size) {
        String key = sort == null || sort.isBlank() ? "startTime" : sort.trim();
        String property = SORTABLE.get(key);
        if (property == null) {
            throw ApiException.badRequest("Tham số 'sort' chỉ nhận: " + String.join(", ", SORTABLE.keySet().stream().sorted().toList()) + ".");
        }
        // Thêm id làm khóa phụ để thứ tự giữa các trang ổn định khi nhiều hoạt động trùng giá trị sắp xếp
        Sort sorting = Sort.by(QueryParams.direction(order), property).and(Sort.by("id"));
        Pageable pageable = QueryParams.page(page, size, sorting);

        Page<Activity> result = activityRepository.findAll(ActivitySpecifications.publicSearch(filter), pageable);
        Map<Long, Long> counts = approvedCounts(result.getContent().stream().map(Activity::getId).toList());
        return PageResponse.of(result.map(a -> ActivityDto.from(a, counts.getOrDefault(a.getId(), 0L))));
    }

    /** Hoạt động đã bị admin ẩn (HIDDEN) coi như không tồn tại; hoạt động đã hủy (CANCELLED) vẫn xem được chi tiết. */
    public ActivityDto get(Long id) {
        Activity activity = activityRepository.findWithDetailsById(id)
                .filter(a -> a.getStatus() != ActivityStatus.HIDDEN)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy hoạt động."));
        long approved = registrationRepository.countByActivityIdAndStatus(id, RegistrationStatus.APPROVED);
        return ActivityDto.from(activity, approved);
    }

    /** Số đăng ký APPROVED theo hoạt động, trong một truy vấn; hoạt động không có ai không xuất hiện trong map. */
    public Map<Long, Long> approvedCounts(Collection<Long> activityIds) {
        Map<Long, Long> counts = new HashMap<>();
        if (activityIds.isEmpty()) {
            return counts;
        }
        for (ActivityRegistrationRepository.ApprovedCount row : registrationRepository.countApprovedByActivityIds(activityIds)) {
            counts.put(row.getActivityId(), row.getTotal());
        }
        return counts;
    }
}
