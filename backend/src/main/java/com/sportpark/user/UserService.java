package com.sportpark.user;

import com.sportpark.common.web.ApiException;
import com.sportpark.sport.SportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final SportRepository sportRepository;

    public UserService(UserRepository userRepository, SportRepository sportRepository) {
        this.userRepository = userRepository;
        this.sportRepository = sportRepository;
    }

    @Transactional(readOnly = true)
    public UserDto getProfile(Long userId) {
        return UserDto.from(load(userId));
    }

    @Transactional
    public UserDto updateProfile(Long userId, UpdateProfileRequest request) {
        User user = load(userId);

        if (request.fullName() != null) {
            String fullName = request.fullName().trim();
            if (fullName.length() < 2) {
                throw ApiException.badRequest("Họ và tên phải từ 2 đến 120 ký tự.");
            }
            user.setFullName(fullName);
        }
        if (request.phone() != null) {
            user.setPhone(blankToNull(request.phone()));
        }
        if (request.avatarUrl() != null) {
            user.setAvatarUrl(blankToNull(request.avatarUrl()));
        }
        if (request.skillLevel() != null) {
            user.setSkillLevel(request.skillLevel());
        }
        if (request.birthDate() != null) {
            user.setBirthDate(request.birthDate());
        }
        if (request.address() != null) {
            user.setAddress(blankToNull(request.address()));
        }
        if (request.bio() != null) {
            user.setBio(blankToNull(request.bio()));
        }
        if (request.favoriteSport() != null) {
            String code = request.favoriteSport().trim();
            user.setFavoriteSport(code.isEmpty() ? null : sportRepository.findByCode(code)
                    .orElseThrow(() -> ApiException.badRequest("Môn thể thao không tồn tại.")));
        }
        // Các thay đổi được Hibernate tự ghi khi transaction kết thúc (dirty checking)
        return UserDto.from(user);
    }

    private User load(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> ApiException.unauthorized("Phiên đăng nhập không hợp lệ. Vui lòng đăng nhập lại."));
    }

    private static String blankToNull(String value) {
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
