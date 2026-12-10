package com.example.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Configuracion de conexion JDBC para MySQL.
 * Permite sobreescribir mediante propiedades JVM (-Ddb.url, -Ddb.user, -Ddb.password)
 * o variables de entorno (DB_URL, DB_USER, DB_PASSWORD).
 */
public record DatabaseConfig(String url, String user, String password) {

    public DatabaseConfig {
        Objects.requireNonNull(url, "La URL JDBC no puede ser nula");
        Objects.requireNonNull(user, "El usuario de BD no puede ser nulo");
        password = password == null ? "" : password;
    }

    public static DatabaseConfig forDatabase(String databaseName) {
        String defaultUrl = "jdbc:mysql://localhost:3306/" + databaseName
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        String url = resolve("db.url", "DB_URL", defaultUrl);
        String user = resolve("db.user", "DB_USER", "root");
        String password = resolve("db.password", "DB_PASSWORD", "");
        return new DatabaseConfig(url, user, password);
    }

    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static String resolve(String sysProp, String envVar, String defaultValue) {
        String propValue = System.getProperty(sysProp);
        if (propValue != null && !propValue.isBlank()) {
            return propValue;
        }
        String envValue = System.getenv(envVar);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }
        return defaultValue;
    }
}
