package com.sportpark.user;

import com.sportpark.common.web.ApiException;
import com.sportpark.security.AppUserPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class AvatarController {

    public record Upload(@NotBlank(message = "Vui lòng chọn ảnh.")
                         @Size(max = 1_400_000, message = "Ảnh quá lớn.") String image) {
    }

    private final AvatarService avatars;
    private final UserService userService;

    public AvatarController(AvatarService avatars, UserService userService) {
        this.avatars = avatars;
        this.userService = userService;
    }

    @PutMapping("/me/avatar")
    public UserDto upload(@AuthenticationPrincipal AppUserPrincipal me, @Valid @RequestBody Upload body) {
        avatars.save(me.id(), body.image());
        return userService.getProfile(me.id());
    }

    @DeleteMapping("/me/avatar")
    public UserDto remove(@AuthenticationPrincipal AppUserPrincipal me) {
        avatars.delete(me.id());
        return userService.getProfile(me.id());
    }

    /** Công khai để thẻ img dùng được; khóa ngẫu nhiên đổi mỗi lần tải ảnh nên cho cache lâu. */
    @GetMapping("/avatars/{key}")
    public ResponseEntity<byte[]> image(@PathVariable UUID key) {
        byte[] data = avatars.load(key).orElseThrow(() -> ApiException.notFound("Không tìm thấy ảnh."));
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic())
                .body(data);
    }
}
