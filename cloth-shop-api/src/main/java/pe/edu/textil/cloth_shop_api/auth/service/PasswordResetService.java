package pe.edu.textil.cloth_shop_api.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.textil.cloth_shop_api.auth.entity.PasswordResetToken;
import pe.edu.textil.cloth_shop_api.auth.repository.PasswordResetTokenRepository;
import pe.edu.textil.cloth_shop_api.auth.repository.UserRepository;
import pe.edu.textil.cloth_shop_api.notifications.service.EmailService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PasswordResetService {
    
    private final UserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final PasswordEncoder encoder;
    private final EmailService email;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    @Async("taskExecutor")
    @Transactional
    public void requestReset(String address){
        users.findByEmail(address).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            tokens.deleteByUserId(user.getId());
            tokens.save(new PasswordResetToken(
                hash(token), user.getId(), Instant.now().plus(Duration.ofMinutes(30))));
            email.sendEmail(user.getEmail(), "Restablece tu contraseña", "Crea tu nueva contraseña aquí (Vence en 30 minutos):\n" + frontendUrl + "/reset-password?token=" + token);
        });
    }

    @Transactional
    public void reset(String token, String newPassword){
        var saved = tokens.findById(hash(token))
                .filter(t -> t.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(()-> new IllegalArgumentException("El enlace no es válido o ya venció"));
        var user = users.findById(saved.getUserId()).orElseThrow();
        user.setPassword(encoder.encode(newPassword));
        tokens.delete(saved);
    }

    private static String hash(String value){
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
        .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e){
            throw new IllegalStateException(e);
        }
    }
}
