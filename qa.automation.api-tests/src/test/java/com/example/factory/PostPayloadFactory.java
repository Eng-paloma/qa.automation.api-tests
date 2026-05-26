package com.example.factory;

public final class PostPayloadFactory {

    private PostPayloadFactory() {
        // Evita instanciação da factory.
    }

    public static String createPost() {
        return """
            {
              "title": "Treinando automação API",
              "body": "Projeto didático com Java + Rest Assured",
              "userId": 10
            }
            """;
    }

    public static String putPost(int id) {
        return """
            {
              "id": %d,
              "title": "Título atualizado com PUT",
              "body": "Conteúdo atualizado com PUT",
              "userId": 1
            }
            """.formatted(id);
    }

    public static String patchTitle() {
        return """
            {
              "title": "Título parcial com PATCH"
            }
            """;
    }
}
