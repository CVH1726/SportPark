package com.sportpark.park;

import com.sportpark.common.PublishStatus;
import com.sportpark.common.web.ApiException;
import com.sportpark.common.web.QueryParams;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Đọc dữ liệu công viên cho khách. Toàn bộ chuyển sang DTO diễn ra trong transaction vì open-in-view đang tắt. */
@Service
@Transactional(readOnly = true)
public class ParkService {

    private static final double EARTH_RADIUS_KM = 6371.0088;

    private final ParkRepository parkRepository;

    public ParkService(ParkRepository parkRepository) {
        this.parkRepository = parkRepository;
    }

    /**
     * @param sort "name" (mặc định), "rating" (cao trước) hoặc "distance" (gần trước, bắt buộc có lat và lng)
     */
    public List<ParkDto> list(String q, List<String> sports, String district, String ward,
                              Double lat, Double lng, String sort) {
        boolean hasPosition = lat != null && lng != null;
        if ((lat == null) != (lng == null)) {
            throw ApiException.badRequest("Cần truyền cả 'lat' và 'lng' để tính khoảng cách.");
        }
        if (hasPosition && (lat < -90 || lat > 90 || lng < -180 || lng > 180)) {
            throw ApiException.badRequest("Tọa độ 'lat'/'lng' không hợp lệ.");
        }
        String sortKey = sort == null || sort.isBlank() ? "name" : sort.trim().toLowerCase(Locale.ROOT);
        if (!List.of("name", "rating", "distance").contains(sortKey)) {
            throw ApiException.badRequest("Tham số 'sort' chỉ nhận name, rating hoặc distance.");
        }
        if (sortKey.equals("distance") && !hasPosition) {
            throw ApiException.badRequest("Sắp xếp theo khoảng cách cần có 'lat' và 'lng'.");
        }

        var spec = ParkSpecifications.publicSearch(
                QueryParams.text(q), QueryParams.list(sports), QueryParams.text(district), QueryParams.text(ward));
        List<ParkDto> result = parkRepository.findAll(spec, Sort.by("name").and(Sort.by("id"))).stream()
                .map(p -> ParkDto.from(p, hasPosition ? distanceKm(lat, lng, p) : null))
                .toList();

        if (sortKey.equals("distance")) {
            return result.stream()
                    .sorted(Comparator.comparing(ParkDto::distanceKm, Comparator.nullsLast(Comparator.naturalOrder())))
                    .toList();
        }
        if (sortKey.equals("rating")) {
            return result.stream()
                    .sorted(Comparator.comparing(ParkDto::rating, Comparator.nullsLast(Comparator.reverseOrder())))
                    .toList();
        }
        return result;
    }

    public ParkDto get(String slug, Double lat, Double lng) {
        if ((lat == null) != (lng == null)) {
            throw ApiException.badRequest("Cần truyền cả 'lat' và 'lng' để tính khoảng cách.");
        }
        Park park = parkRepository.findBySlugAndStatus(slug, PublishStatus.VISIBLE)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy công viên."));
        return ParkDto.from(park, lat != null ? distanceKm(lat, lng, park) : null);
    }

    /** Khoảng cách đường chim bay (haversine), làm tròn 1 chữ số thập phân; null nếu công viên chưa có tọa độ. */
    private static Double distanceKm(double lat, double lng, Park park) {
        if (park.getLatitude() == null || park.getLongitude() == null) {
            return null;
        }
        double dLat = Math.toRadians(park.getLatitude() - lat);
        double dLng = Math.toRadians(park.getLongitude() - lng);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat)) * Math.cos(Math.toRadians(park.getLatitude())) * Math.pow(Math.sin(dLng / 2), 2);
        double km = 2 * EARTH_RADIUS_KM * Math.asin(Math.min(1.0, Math.sqrt(a)));
        return Math.round(km * 10.0) / 10.0;
    }
}
