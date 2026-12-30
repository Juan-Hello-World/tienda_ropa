package pe.edu.textil.cloth_shop_api.auth.dto;

import jakarta.validation.constraints.NotBlank;


public record GoogleLoginRequest(
    @NotBlank(message = "El token de Google es obligatorio")
    String idToken) {}
