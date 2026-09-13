package com.canbey.bankatm.config;

public final class DatabaseConfig {

    private DatabaseConfig() {
    }

    public static String getUrl() {
        return getEnvOrDefault(
                "BANKATM_DB_URL",
                "jdbc:postgresql://localhost:5432/bankatm"
        );
    }

    public static String getUsername() {
        return getEnvOrDefault("BANKATM_DB_USERNAME", "postgres");
    }

    public static String getPassword() {
        return getRequiredEnv("BANKATM_DB_PASSWORD");
    }

    private static String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    private static String getRequiredEnv(String key) {
        String value = System.getenv(key);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Required environment variable is missing: " + key
            );
        }

        return value;
    }
}