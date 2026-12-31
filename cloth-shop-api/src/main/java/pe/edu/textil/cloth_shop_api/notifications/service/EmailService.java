package pe.edu.textil.cloth_shop_api.notifications.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class EmailService {

    private final RestClient client = RestClient.create("https://api.brevo.com/v3");

    @Value("${BREVO_API_KEY:}")
    private String apiKey;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    @Value("${app.admin.notification-email:admin@tienda.pe}")
    private String adminEmail;

    public void sendEmail(String to, String subject, String body) {
        if (apiKey.isBlank() || fromEmail.isBlank()) {
            log.info("[MAIL DESACTIVADO] Para: {} | Asunto: {}", to, subject);
            return;
        }
        try {
            client.post()
                    .uri("/smtp/email")
                    .header("api-key", apiKey)
                    .body(Map.of(
                            "sender", Map.of("name", "Textil Store", "email", fromEmail),
                            "to", List.of(Map.of("email", to)),
                            "subject", subject,
                            "textContent", body))
                    .retrieve()
                    .toBodilessEntity();
            log.info("Correo enviado: {}", subject);
        } catch (Exception ex) {
            log.error("Error enviando correo a {}: {}", to, ex.getMessage());
        }
    }

    public String getAdminEmail() {
        return adminEmail;
    }
}