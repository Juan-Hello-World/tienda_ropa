package pe.edu.textil.cloth_shop_api.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pe.edu.textil.cloth_shop_api.auth.entity.Role;
import pe.edu.textil.cloth_shop_api.auth.entity.User;
import pe.edu.textil.cloth_shop_api.auth.repository.UserRepository;
import pe.edu.textil.cloth_shop_api.catalog.entity.Product;
import pe.edu.textil.cloth_shop_api.catalog.entity.ProductVariant;
import pe.edu.textil.cloth_shop_api.catalog.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@Profile("!prod")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @SuppressWarnings("null")
    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@tienda.pe")) {
            User admin = User.builder()
                    .fullName("Administrador Tienda")
                    .email("admin@tienda.pe")
                    .password(passwordEncoder.encode("Admin123!"))
                    .phone("999999999")
                    .role(Role.ROLE_ADMIN)
                    .build();
            userRepository.save(admin);
        }

        if (productRepository.count() > 0) return;

        Product p1 = Product.builder()
                .title("Polo Clásico Pique 100% Algodón")
                .description("Polo manga corta de alta durabilidad, cuello camisero.")
                .price(new BigDecimal("49.90"))
                .imageUrl("https://images.unsplash.com/photo-1521572267360-ee0c2909d518?w=600")
                .build();

        p1.setVariants(List.of(
                ProductVariant.builder().product(p1).size("S").stock(15).build(),
                ProductVariant.builder().product(p1).size("M").stock(20).build(),
                ProductVariant.builder().product(p1).size("L").stock(10).build(),
                ProductVariant.builder().product(p1).size("XL").stock(5).build()
        ));

        Product p2 = Product.builder()
                .title("Polo Oversize Urban Street")
                .description("Corte relajado moderno con algodón reactivo premium.")
                .price(new BigDecimal("59.90"))
                .imageUrl("https://images.unsplash.com/photo-1583743814966-8936f5b7be1a?w=600")
                .build();

        p2.setVariants(List.of(
                ProductVariant.builder().product(p2).size("S").stock(8).build(),
                ProductVariant.builder().product(p2).size("M").stock(12).build(),
                ProductVariant.builder().product(p2).size("L").stock(14).build()
        ));

        productRepository.saveAll(List.of(p1, p2));
    }
}