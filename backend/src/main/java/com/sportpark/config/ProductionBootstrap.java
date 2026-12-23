package com.sportpark.config;

import com.sportpark.user.Role;
import com.sportpark.user.User;
import com.sportpark.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * Chạy khi KHÔNG nạp dữ liệu mẫu (production): tạo danh mục môn thể thao nếu trống,
 * và tạo tài khoản quản trị đầu tiên từ ADMIN_EMAIL / ADMIN_PASSWORD.
 */
@Component
@ConditionalOnProperty(name = "sportpark.seed.enabled", havingValue = "false", matchIfMissing = true)
public class ProductionBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ProductionBootstrap.class);

    private final DataSource dataSource;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public ProductionBootstrap(DataSource dataSource, UserRepository users, PasswordEncoder encoder,
                               @Value("${sportpark.admin.email:}") String email,
                               @Value("${sportpark.admin.password:}") String password) {
        this.dataSource = dataSource;
        this.users = users;
        this.encoder = encoder;
        this.email = email.trim().toLowerCase();
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        Long sports = new JdbcTemplate(dataSource).queryForObject("SELECT COUNT(*) FROM sports", Long.class);
        if (sports != null && sports == 0) {
            var script = new ResourceDatabasePopulator(new ClassPathResource("db/bootstrap/sports.sql"));
            script.setSqlScriptEncoding("UTF-8");
            script.execute(dataSource);
            log.info("Đã tạo danh mục môn thể thao.");
        }
        // Chỉ tạo mới, không bao giờ đổi mật khẩu hay nâng quyền tài khoản đã có
        if (email.isEmpty() || users.existsByEmailIgnoreCase(email)) {
            return;
        }
        if (password.length() < 12) {
            throw new IllegalStateException("ADMIN_PASSWORD phải có ít nhất 12 ký tự.");
        }
        User admin = new User();
        admin.setEmail(email);
        admin.setFullName("Quản trị viên");
        admin.setPasswordHash(encoder.encode(password));
        admin.setRole(Role.ADMIN);
        users.save(admin);
        log.info("Đã tạo tài khoản quản trị {}", email);
    }
}
