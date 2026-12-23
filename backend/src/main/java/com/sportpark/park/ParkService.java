package com.sportpark.park;

import java.util.Comparator;
import com.sportpark.common.PublishStatus;
import com.sportpark.common.web.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Đọc công viên cho khách (chỉ VISIBLE). Chuyển sang DTO trong transaction vì open-in-view đang tắt. */
@Service
@Transactional(readOnly = true)
public class ParkService {

    private final ParkRepository parkRepository;

    public ParkService(ParkRepository parkRepository) {
        this.parkRepository = parkRepository;
    }

    /** Lọc công viên; có lat + lng thì tính distanceKm. sort: name | rating | distance. */
    public List<ParkDto> list(String keyword, List<String> sports, String district, String ward,
                              Double lat, Double lng, String sort) {
        Comparator<ParkDto> order = switch (sort) {
            case "name" -> Comparator.comparing(ParkDto::name);
            case "rating" -> Comparator.comparing(ParkDto::rating, Comparator.nullsLast(Comparator.reverseOrder()));
            case "distance" -> Comparator.comparing(ParkDto::distanceKm, Comparator.nullsLast(Comparator.naturalOrder()));
            default -> throw ApiException.badRequest("Tham số 'sort' không hợp lệ.");
        };
        return parkRepository.findAll(ParkSpecifications.publicSearch(keyword, sports, district, ward)).stream()
                .map(p -> ParkDto.from(p, distanceKm(lat, lng, p.getLatitude(), p.getLongitude())))
                .sorted(order)
                .toList();
    }

    private static Double distanceKm(Double lat1, Double lng1, Double lat2, Double lng2) {
        if (lat1 == null || lng1 == null || lat2 == null || lng2 == null) {
            return null;
        }
        double a = Math.pow(Math.sin(Math.toRadians(lat2 - lat1) / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(Math.toRadians(lng2 - lng1) / 2), 2);
        return Math.round(6371 * 2 * Math.asin(Math.sqrt(a)) * 10) / 10.0;
    }

    public ParkDto get(String slug) {
        return parkRepository.findBySlugAndStatus(slug, PublishStatus.VISIBLE)
                .map(ParkDto::from)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy công viên."));
    }
}
