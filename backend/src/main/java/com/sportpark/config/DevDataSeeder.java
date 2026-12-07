package com.sportpark.config;

import com.sportpark.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

/**
 * Nạp dữ liệu mẫu cho môi trường dev (file db/seed/dev-seed.sql, sinh bằng tools/generate-seed.js).
 *
 * <p>Chỉ chạy khi {@code sportpark.seed.enabled=true} (profile "dev") và bảng users đang trống.
 * Cố ý KHÔNG đặt trong Flyway: dữ liệu mẫu chứa tài khoản có mật khẩu đã biết, không bao giờ được lên production,
 * và không nên làm rối thứ tự version của các migration schema.</p>
 */
@Component
@ConditionalOnProperty(prefix = "sportpark.seed", name = "enabled", havingValue = "true")
public class DevDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);
    private static final String SEED_SCRIPT = "db/seed/dev-seed.sql";

    private final DataSource dataSource;
    private final UserRepository userRepository;

    public DevDataSeeder(DataSource dataSource, UserRepository userRepository) {
        this.dataSource = dataSource;
        this.userRepository = userRepository;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (userRepository.count() > 0) {
            log.info("Bỏ qua nạp dữ liệu mẫu: bảng users đã có dữ liệu.");
            return;
        }

        ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ClassPathResource(SEED_SCRIPT));
        populator.setSqlScriptEncoding("UTF-8");

        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                populator.populate(connection);
                connection.commit();
            } catch (Exception e) {
                connection.rollback();
                throw e;
            }
        }
        log.info("Đã nạp dữ liệu mẫu dev từ {} ({} người dùng).", SEED_SCRIPT, userRepository.count());
    }
}
