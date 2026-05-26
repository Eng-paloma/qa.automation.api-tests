package com.example.base;

import com.example.config.TestConfig;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

public abstract class BaseApiTest {

    @BeforeAll
    static void baseSetup() {
        // Base URI configurável por ambiente.
        RestAssured.baseURI = TestConfig.baseUrl();

        // Loga request/response automaticamente quando uma validação falha.
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected RequestSpecification request() {
        // Método único para padrão de request entre os testes.
        return RestAssured.given()
            .contentType(ContentType.JSON)
            .accept(ContentType.JSON);
    }
}
