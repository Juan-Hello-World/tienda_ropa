package pe.edu.textil.cloth_shop_api.auth.service;

import lombok.RequiredArgsConstructor;


import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;


import pe.edu.textil.cloth_shop_api.auth.dto.AuthResponse;
import pe.edu.textil.cloth_shop_api.auth.dto.GoogleLoginRequest;
import pe.edu.textil.cloth_shop_api.auth.dto.LoginRequest;
import pe.edu.textil.cloth_shop_api.auth.dto.RegisterRequest;
import pe.edu.textil.cloth_shop_api.auth.entity.Role;
import pe.edu.textil.cloth_shop_api.auth.entity.User;
import pe.edu.textil.cloth_shop_api.auth.repository.UserRepository;
import pe.edu.textil.cloth_shop_api.security.JwtService;
import pe.edu.textil.cloth_shop_api.security.UserPrincipal;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @SuppressWarnings("null")
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("El email ya está registrado");
        }

        User user = User.builder()
                .fullName(request.fullName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .phone(request.phone())
                .role(Role.ROLE_CUSTOMER)
                .build();

        userRepository.save(user);

        UserPrincipal principal = new UserPrincipal(user);
        String token = jwtService.generateToken(principal, Map.of("role", user.getRole().name()));

        return AuthResponse.of(token, user.getId(), user.getEmail(), user.getFullName(),user.getPhone() ,user.getRole());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Credenciales inválidas"));

        UserPrincipal principal = new UserPrincipal(user);
        String token = jwtService.generateToken(principal, Map.of("role", user.getRole().name()));

        return AuthResponse.of(token, user.getId(), user.getEmail(), user.getFullName(),user.getPhone() ,user.getRole());
    }

    @Transactional
    public AuthResponse registerAdmin(RegisterRequest request){
        if (userRepository.existsByEmail(request.email())){
            throw new IllegalArgumentException("El email ya está registrado");
        }

        User admin = User.builder()
            .fullName(request.fullName())
            .email(request.email())
            .password(passwordEncoder.encode(request.password()))
            .phone(request.phone())
            .role(Role.ROLE_ADMIN)
            .build();

        userRepository.save(admin);

        return AuthResponse.of(null, admin.getId(), admin.getEmail(), admin.getFullName(),admin.getPhone() ,admin.getRole());
    }

    //Google
    @Value("${app.google.client-id:}")
    private String googleClientId;
    @Transactional
    public AuthResponse loginWithGoogle(GoogleLoginRequest request){
        if (googleClientId == null || googleClientId.isBlank()){
            throw new IllegalStateException("Google Client ID no configurado en el servidor");
        }
        RestClient restClient = RestClient.create();
        @SuppressWarnings("unchecked")
        Map<String, Object> tokenInfo = restClient.get()
                .uri("https://oauth2.googleapis.com/tokeninfo?id_token={token}", request.idToken())
                .retrieve()
                .body(Map.class);
        if (tokenInfo == null || !googleClientId.equals(tokenInfo.get("aud"))){
            throw new IllegalArgumentException("Token de Google inválido para esta aplicación");
        }

        String emailVerified = String.valueOf(tokenInfo.get("email_verified"));
        if (!"true".equalsIgnoreCase(emailVerified)){
            throw new IllegalArgumentException("El correo de Google no está verificado");
        }

        String email = String.valueOf(tokenInfo.get("email"));
        String name = tokenInfo.get("name") != null
            ? String.valueOf(tokenInfo.get("name"))
            : email.split("@")[0];
        
        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = User.builder()
                .fullName(name)
                .email(email)
                .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                .role(Role.ROLE_CUSTOMER)
                .build();
            return userRepository.save(newUser);
        });

        UserPrincipal principal = new UserPrincipal(user);
        String token = jwtService.generateToken(principal, Map.of("role",user.getRole().name()));

        return AuthResponse.of(
            token,
            user.getId(),
            user.getEmail(),
            user.getFullName(),
            user.getPhone(),
            user.getRole()
        );
    }
}