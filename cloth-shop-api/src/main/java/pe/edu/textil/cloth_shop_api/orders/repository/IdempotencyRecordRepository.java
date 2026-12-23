package pe.edu.textil.cloth_shop_api.orders.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.textil.cloth_shop_api.orders.entity.IdempotencyRecord;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecord, UUID> {

    Optional<IdempotencyRecord> findByOperationNameAndIdempotencyKey(
            String operationName,
            String idempotencyKey
    );

    void deleteByOperationNameAndIdempotencyKey(String operationName, String idempotencyKey);

    @Modifying
    @Query("DELETE FROM IdempotencyRecord r WHERE r.expiresAt < :now")
    int deleteExpiredBefore(@Param("now") Instant now);
}