package com.example.tests;

import com.example.base.BaseApiTest;
import com.example.client.PostsClient;
import com.example.factory.PostPayloadFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

class ApiAutomationTest extends BaseApiTest {

    private PostsClient posts;

    @BeforeEach
    void initClient() {
        // Evita duplicação na criação do client em cada teste.
        posts = new PostsClient(request());
    }

    @Test
    @DisplayName("GET /posts/1 deve retornar 200 e conteúdo esperado")
    void shouldGetPostByIdSuccessfully() {
        // Client concentra endpoints e facilita manutenção.
        posts.getById(1).then()
            .statusCode(200)
            // Validamos dados principais de resposta.
            .body("id", equalTo(1))
            .body("userId", notNullValue())
            .body("title", notNullValue())
            .body("body", notNullValue())
            // Validamos contrato de retorno por schema.
            .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Test
    @DisplayName("POST /posts deve retornar 201 e ecoar payload")
    void shouldCreatePostSuccessfully() {
        posts.create(PostPayloadFactory.createPost()).then()
            .statusCode(201)
            // No JSONPlaceholder o retorno é simulado, mas útil para aprendizado.
            .body("title", equalTo("Treinando automação API"))
            .body("body", equalTo("Projeto didático com Java + Rest Assured"))
            .body("userId", equalTo(10))
            .body("id", notNullValue());
    }

    @Test
    @DisplayName("PUT /posts/1 deve retornar 200 e atualizar conteúdo")
    void shouldUpdatePostWithPutSuccessfully() {
        posts.put(1, PostPayloadFactory.putPost(1)).then()
            .statusCode(200)
            // Em API fake, validamos espelho do payload.
            .body("id", equalTo(1))
            .body("title", equalTo("Título atualizado com PUT"))
            .body("body", equalTo("Conteúdo atualizado com PUT"))
            .body("userId", equalTo(1));
    }

    @Test
    @DisplayName("PATCH /posts/1 deve retornar 200 e atualizar parcialmente")
    void shouldUpdatePostPartiallyWithPatchSuccessfully() {
        posts.patch(1, PostPayloadFactory.patchTitle()).then()
            .statusCode(200)
            .body("title", equalTo("Título parcial com PATCH"));
    }

    @Test
    @DisplayName("DELETE /posts/1 deve retornar status de sucesso")
    void shouldDeletePostSuccessfully() {
        posts.delete(1).then()
            // JSONPlaceholder costuma responder 200 para DELETE.
            .statusCode(200);
    }

    @Test
    @DisplayName("GET em rota inválida deve retornar 404")
    void shouldReturn404WhenRouteDoesNotExist() {
        // Cenário negativo básico para API.
        posts.getInvalidRoute().then()
            .statusCode(404);
    }
}
