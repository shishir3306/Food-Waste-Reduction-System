package com.fooddonation.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class DatabaseConfig {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/food_donation_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private final String url;
    private final String user;
    private final String password;

    private DatabaseConfig(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static DatabaseConfig load() {
        Properties properties = new Properties();
        loadFromClasspath(properties);
        loadFromFile(Path.of("database.properties"), properties);
        loadFromFile(Path.of("src/main/resources/database.properties"), properties);
        String url = firstNonBlank(System.getProperty("db.url"), System.getenv("FDR_DB_URL"),
                properties.getProperty("db.url"), DEFAULT_URL);
        String user = firstNonBlank(System.getProperty("db.user"), System.getenv("FDR_DB_USER"),
                properties.getProperty("db.user"), DEFAULT_USER);
        String password = firstNonBlank(System.getProperty("db.password"), System.getenv("FDR_DB_PASSWORD"),
                properties.getProperty("db.password"), DEFAULT_PASSWORD);
        return new DatabaseConfig(url, user, password);
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    private static void loadFromClasspath(Properties properties) {
        try (InputStream in = DatabaseConfig.class.getClassLoader().getResourceAsStream("database.properties")) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException ignored) {
        }
    }

    private static void loadFromFile(Path path, Properties properties) {
        if (!Files.exists(path)) {
            return;
        }
        try (InputStream in = Files.newInputStream(path)) {
            properties.load(in);
        } catch (IOException ignored) {
        }
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }
}
