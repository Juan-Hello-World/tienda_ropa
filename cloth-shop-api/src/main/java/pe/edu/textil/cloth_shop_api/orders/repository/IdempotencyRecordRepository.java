package pe.edu.textil.cloth_shop_api.orders.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.textil.cloth_shop_api.orders.entity.IdempotencyRecord;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecord, UUID> {

    Optional<IdempotencyRecord> findByOperationNameAndIdempotencyKey(
            String operationName,
            String idempotencyKey
    );

    void deleteByOperationNameAndIdempotencyKey(String operationName, String idempotencyKey);

    void deleteByExpiresAtBefore(Instant now);
}