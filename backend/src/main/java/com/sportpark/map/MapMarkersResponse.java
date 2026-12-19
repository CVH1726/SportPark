package com.sportpark.map;

import java.util.List;

/** truncated = true khi có nhiều hơn số marker tối đa của một lần gọi (hãy thu hẹp bộ lọc). */
public record MapMarkersResponse(List<MapMarkerDto> markers, long total, boolean truncated) {
}
