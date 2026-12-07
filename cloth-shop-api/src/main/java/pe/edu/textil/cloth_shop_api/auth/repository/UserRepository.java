package pe.edu.textil.cloth_shop_api.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.textil.cloth_shop_api.auth.entity.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}