package com.example.client;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class PostsClient {

    private final RequestSpecification request;

    public PostsClient(RequestSpecification request) {
        this.request = request;
    }

    public Response getById(int id) {
        return request.when().get("/posts/{id}", id);
    }

    public Response create(String body) {
        return request.body(body).when().post("/posts");
    }

    public Response put(int id, String body) {
        return request.body(body).when().put("/posts/{id}", id);
    }

    public Response patch(int id, String body) {
        return request.body(body).when().patch("/posts/{id}", id);
    }

    public Response delete(int id) {
        return request.when().delete("/posts/{id}", id);
    }

    public Response getInvalidRoute() {
        return request.when().get("/rota-que-nao-existe");
    }
}
