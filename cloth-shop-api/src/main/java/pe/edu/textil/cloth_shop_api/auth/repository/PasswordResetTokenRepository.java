package pe.edu.textil.cloth_shop_api.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.textil.cloth_shop_api.auth.entity.PasswordResetToken;
import java.util.UUID;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, String>{
    void deleteByUserId(UUID userId);
}