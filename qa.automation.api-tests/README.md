# Projeto didático - Automação de API em Java

Este projeto mostra automação de API com padrão próximo de times QA profissionais, usando:
- Java 17
- Maven
- JUnit 5
- Rest Assured
- JSON Schema Validator

API de teste utilizada:
- https://jsonplaceholder.typicode.com

## Estrutura do projeto

- `com.example.base`: setup comum dos testes
- `com.example.config`: configuração de ambiente (`baseUrl`)
- `com.example.client`: client por recurso
- `com.example.factory`: fábrica de payloads
- `com.example.tests`: cenários funcionais e HTTPS/TLS
- `src/test/resources/schemas`: contratos JSON Schema

## Cobertura implementada

- Métodos HTTP: `GET`, `POST`, `PUT`, `PATCH`, `DELETE`
- Cenário negativo: rota inválida com `404`
- Contrato: validação de schema JSON
- Segurança HTTPS/TLS:
  - protocolo HTTPS
  - handshake TLS
  - cipher suite válida
  - sessão TLS com host correto
  - bloqueio de TLS legado (`TLSv1` e `TLSv1.1`)
  - certificado X509 válido
  - sem downgrade para HTTP

## Como rodar

```bash
mvn clean test
```

## URL por ambiente

- Propriedade JVM:
```bash
mvn test -DbaseUrl=https://sua-api.com
```
- Ou variável de ambiente `BASE_URL`

## CI

Workflow disponível em `.github/workflows/api-tests.yml`.

## Observação didática

O código contém comentários `//` para facilitar aprendizado.
