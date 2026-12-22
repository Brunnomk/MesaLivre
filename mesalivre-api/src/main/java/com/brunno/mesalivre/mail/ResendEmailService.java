package com.brunno.mesalivre.mail;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class ResendEmailService {

    private final RestClient restClient;
    private final String apiKey;
    private final String from;

    public ResendEmailService(
            @Value("${resend.api-key:}") String apiKey,
            @Value("${resend.from:${MAIL_FROM:noreply@mesalivre.com}}") String from
    ) {
        this.apiKey = apiKey;
        this.from = from;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.resend.com")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public void sendEmail(String to, String subject, String html) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("RESEND_API_KEY não está configurada.");
        }

        Map<String, Object> body = Map.of(
                "from", from,
                "to", List.of(to),
                "subject", subject,
                "html", html
        );

        restClient.post()
                .uri("/emails")
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }

    public void sendOtpCode(String to, String code) {
        String html = "<div style=\"font-family: Arial, sans-serif; line-height: 1.5;\">"
                + "<h2>Código de verificação — MesaLivre</h2>"
                + "<p>Usa este código para confirmar o teu acesso:</p>"
                + "<p style=\"font-size: 28px; font-weight: bold; letter-spacing: 6px;\">" + code + "</p>"
                + "<p>Este código expira em 10 minutos. Se não foste tu, ignora este e-mail.</p>"
                + "</div>";

        sendEmail(to, "Seu código de acesso MesaLivre: " + code, html);
    }
}
