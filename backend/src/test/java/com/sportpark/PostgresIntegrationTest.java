package com.sportpark;

import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Lớp cha cho các test tích hợp: một container PostgreSQL dùng chung cho mọi lớp test (khởi động một lần),
 * profile "dev" để nạp dữ liệu mẫu. Không có Docker thì các test kế thừa được bỏ qua.
 */
@ActiveProfiles("dev")
@EnabledIf(value = "dockerAvailable", disabledReason = "Cần Docker để chạy Testcontainers")
public abstract class PostgresIntegrationTest {

    @ServiceConnection
    protected static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        if (dockerAvailable()) {
            POSTGRES.start();
        }
    }

    static boolean dockerAvailable() {
        try {
            return DockerClientFactory.instance().isDockerAvailable();
        } catch (Throwable e) {
            return false;
        }
    }
}
