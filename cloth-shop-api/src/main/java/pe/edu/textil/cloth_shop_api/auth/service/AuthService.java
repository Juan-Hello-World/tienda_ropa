package pe.edu.textil.cloth_shop_api.auth.service;

import lombok.RequiredArgsConstructor;

import org.apache.xmlbeans.impl.xb.xsdschema.Attribute.Use;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.textil.cloth_shop_api.auth.dto.AuthResponse;
import pe.edu.textil.cloth_shop_api.auth.dto.LoginRequest;
import pe.edu.textil.cloth_shop_api.auth.dto.RegisterRequest;
import pe.edu.textil.cloth_shop_api.auth.entity.Role;
import pe.edu.textil.cloth_shop_api.auth.entity.User;
import pe.edu.textil.cloth_shop_api.auth.repository.UserRepository;
import pe.edu.textil.cloth_shop_api.security.JwtService;
import pe.edu.textil.cloth_shop_api.security.UserPrincipal;

import java.util.Map;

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

        return AuthResponse.of(token, user.getId(), user.getEmail(), user.getFullName(), user.getRole());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Credenciales inválidas"));

        UserPrincipal principal = new UserPrincipal(user);
        String token = jwtService.generateToken(principal, Map.of("role", user.getRole().name()));

        return AuthResponse.of(token, user.getId(), user.getEmail(), user.getFullName(), user.getRole());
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

        return AuthResponse.of(null, admin.getId(), admin.getEmail(), admin.getFullName(), admin.getRole());
    }
}