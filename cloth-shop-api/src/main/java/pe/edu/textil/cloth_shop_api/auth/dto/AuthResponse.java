package pe.edu.textil.cloth_shop_api.auth.dto;

import pe.edu.textil.cloth_shop_api.auth.entity.Role;
import java.util.UUID;

public record AuthResponse(
    String accessToken,
    String tokenType,
    UUID userId,
    String email,
    String fullName,
    String phone,
    Role role
) {
    public static AuthResponse of(String token, UUID userId, String email, String fullName, String phone, Role role) {
        return new AuthResponse(token, "Bearer", userId, email, fullName, phone,role);
    }
}