package pe.edu.textil.cloth_shop_api.orders.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "api_idempotency",
    uniqueConstraints = @UniqueConstraint(columnNames = {"operation_name", "idempotency_key"})
)
@Getter
@NoArgsConstructor
public class IdempotencyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "operation_name", nullable = false, length = 80)
    private String operationName;

    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;

    @Column(nullable = false, length = 64)
    private String fingerprint;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private RecordState state;

    @Column(name = "response_status")
    private Integer responseStatus;

    @Column(name = "response_body", columnDefinition = "TEXT")
    private String responseBody;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    public enum RecordState {
        PENDING,
        COMPLETED
    }

    public static IdempotencyRecord pending(
            String operationName,
            String idempotencyKey,
            String fingerprint,
            Instant expiresAt) {
        IdempotencyRecord record = new IdempotencyRecord();
        record.operationName = operationName;
        record.idempotencyKey = idempotencyKey;
        record.fingerprint = fingerprint;
        record.state = RecordState.PENDING;
        record.expiresAt = expiresAt;
        return record;
    }

    public void markCompleted(int status, String body) {
        this.state = RecordState.COMPLETED;
        this.responseStatus = status;
        this.responseBody = body;
    }
}