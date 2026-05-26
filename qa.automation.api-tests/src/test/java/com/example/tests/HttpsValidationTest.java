package com.example.tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSession;
import java.net.URL;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;

import static org.junit.jupiter.api.Assertions.*;

class HttpsValidationTest {

    private static final String BASE_URL = "https://jsonplaceholder.typicode.com/posts/1";

    private HttpsURLConnection openConnection() throws Exception {
        URL url = new URL(BASE_URL);
        HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();

        // Ajustes timeout
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(10_000);

        // Sem redirecionamento automático para validar protocolo final.
        connection.setInstanceFollowRedirects(false);
        return connection;
    }

    @Test
    @DisplayName("URL deve usar protocolo HTTPS")
    void shouldUseHttpsProtocol() throws Exception {
        URL url = new URL(BASE_URL);

        // Validação 1: protocolo da URL deve ser HTTPS.
        assertEquals("https", url.getProtocol(), "A URL deve usar HTTPS.");
    }

    @Test
    @DisplayName("Handshake TLS deve ocorrer com suíte de cifra válida")
    void shouldPerformTlsHandshake() throws Exception {
        HttpsURLConnection connection = openConnection();

        try {
            connection.connect();

            // Validação 2: resposta HTTP esperada em endpoint válido.
            assertEquals(200, connection.getResponseCode(), "Resposta esperada: HTTP 200.");

            // Validação 3: handshake TLS concluído (cipher suite preenchida).
            String cipherSuite = connection.getCipherSuite();
            assertNotNull(cipherSuite, "Cipher suite não pode ser nula.");
            assertFalse(cipherSuite.isBlank(), "Cipher suite não pode estar vazia.");

            // Validação 4: sessão TLS ativa e host correto.
            SSLSession sslSession = connection.getSSLSession().orElse(null);
            assertNotNull(sslSession, "Sessão SSL/TLS não pode ser nula.");
            assertEquals("jsonplaceholder.typicode.com", sslSession.getPeerHost(),
                "Host do certificado deve corresponder ao endpoint acessado.");

            // Validação 5: bloqueia TLS legado.
            String tlsProtocol = sslSession.getProtocol();
            assertNotNull(tlsProtocol, "Protocolo TLS não pode ser nulo.");
            assertFalse(tlsProtocol.equalsIgnoreCase("TLSv1"), "TLSv1 não é aceitável.");
            assertFalse(tlsProtocol.equalsIgnoreCase("TLSv1.1"), "TLSv1.1 não é aceitável.");
        } finally {
            connection.disconnect();
        }
    }

    @Test
    @DisplayName("Certificado do servidor deve ser X509 e estar dentro da validade")
    void shouldHaveValidServerCertificate() throws Exception {
        HttpsURLConnection connection = openConnection();

        try {
            connection.connect();

            // Validação 6: certificados do servidor devem existir.
            Certificate[] serverCertificates = connection.getServerCertificates();
            assertNotNull(serverCertificates, "Deve existir ao menos um certificado do servidor.");
            assertTrue(serverCertificates.length > 0, "Lista de certificados não pode estar vazia.");

            // Validação 7: cada certificado X509 deve estar válido na data atual.
            for (Certificate certificate : serverCertificates) {
                assertTrue(certificate instanceof X509Certificate,
                    "Certificado retornado deve ser do tipo X509.");

                X509Certificate x509 = (X509Certificate) certificate;
                x509.checkValidity();
            }
        } finally {
            connection.disconnect();
        }
    }

    @Test
    @DisplayName("Conexão não deve sofrer downgrade para HTTP")
    void shouldKeepHttpsProtocolAfterConnection() throws Exception {
        HttpsURLConnection connection = openConnection();

        try {
            connection.connect();

            // Validação 8: após conectar, o protocolo final deve continuar HTTPS.
            assertEquals("https", connection.getURL().getProtocol(),
                "A conexão final não pode ser rebaixada para HTTP.");

            // Reforço: endpoint segue respondendo com sucesso em canal seguro.
            assertEquals(200, connection.getResponseCode(), "Resposta esperada: HTTP 200.");
        } finally {
            connection.disconnect();
        }
    }
}
