package com.petshelter.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Component
public class DatabaseConnectionCheck {
    private static final Logger log = LoggerFactory.getLogger(DatabaseConnectionCheck.class);

    private final DataSource dataSource;

    public DatabaseConnectionCheck(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @PostConstruct
    public void check() {
        try (Connection connection = dataSource.getConnection()) {
            if (!connection.isValid(2)) {
                throw new IllegalStateException("[БД] Соединение с базой данных недействительно");
            }
            log.info("[БД] Подключение к базе данных успешно: {}", connection.getMetaData().getURL());
        } catch (SQLException e) {
            throw new IllegalStateException("[БД] Не удалось подключиться к базе данных", e);
        }
    }
}
