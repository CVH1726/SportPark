package com.sportpark.sport;

import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** API công khai (không cần đăng nhập): danh mục môn thể thao, dùng cho bộ lọc và màu/biểu tượng ở frontend. */
@RestController
@RequestMapping("/api/sports")
public class SportController {

    private final SportRepository sportRepository;

    public SportController(SportRepository sportRepository) {
        this.sportRepository = sportRepository;
    }

    /** GET /api/sports: tất cả môn, theo thứ tự id (cũng là thứ tự trong danh mục ở frontend). */
    @GetMapping
    public List<SportDto> list() {
        return sportRepository.findAll(Sort.by("id")).stream().map(SportDto::from).toList();
    }
}
