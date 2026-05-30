package com.fooddonation.dao;

import com.fooddonation.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {
    private static final DatabaseConfig CONFIG = DatabaseConfig.load();

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {
            // DriverManager can still discover JDBC drivers registered by the classpath.
        }
        return DriverManager.getConnection(CONFIG.getUrl(), CONFIG.getUser(), CONFIG.getPassword());
    }

    public static String connectionSummary() {
        return CONFIG.getUrl() + " as " + CONFIG.getUser();
    }
}
