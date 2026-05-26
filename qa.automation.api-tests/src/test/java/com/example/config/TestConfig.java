package com.example.config;

public final class TestConfig {

    private TestConfig() {
        // Evita instanciação de classe utilitária.
    }

    public static String baseUrl() {
        // Ordem de prioridade:
        // 1) -DbaseUrl=...
        // 2) variável de ambiente BASE_URL
        // 3) URL default didática
        String fromProperty = System.getProperty("baseUrl");
        if (fromProperty != null && !fromProperty.isBlank()) {
            return fromProperty;
        }

        String fromEnv = System.getenv("BASE_URL");
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv;
        }

        return "https://jsonplaceholder.typicode.com";
    }
}
