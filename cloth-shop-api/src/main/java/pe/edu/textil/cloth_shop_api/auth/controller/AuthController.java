package pe.edu.textil.cloth_shop_api.auth.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Map;
import pe.edu.textil.cloth_shop_api.auth.service.PasswordResetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.textil.cloth_shop_api.auth.dto.AuthResponse;
import pe.edu.textil.cloth_shop_api.auth.dto.GoogleLoginRequest;
import pe.edu.textil.cloth_shop_api.auth.dto.LoginRequest;
import pe.edu.textil.cloth_shop_api.auth.dto.RegisterRequest;
import pe.edu.textil.cloth_shop_api.auth.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/admin/register")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<AuthResponse> registerAdmin(@Valid @RequestBody RegisterRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerAdmin(request));
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> loginWithGoogle(@Valid @RequestBody GoogleLoginRequest request) {
        return ResponseEntity.ok(authService.loginWithGoogle(request));
    }
    
    //Contraseñas perdidas
    private final PasswordResetService passwordResetService;

    public record ForgotRequest(@NotBlank @Email String email) {}
    public record ResetRequest(@NotBlank String token, @NotBlank @Size(min =8, max=72) String password){}
    
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgot(@Valid @RequestBody ForgotRequest request) {
        passwordResetService.requestReset(request.email().trim());
        return ResponseEntity.ok(Map.of("message", "Si el correo existe, te enviamos un enlace para recuperar la contraseña."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> reset(@Valid @RequestBody ResetRequest request) {
        passwordResetService.reset(request.token(), request.password());
        return ResponseEntity.noContent().build();
    }
    
    
}