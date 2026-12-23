package pe.edu.textil.cloth_shop_api.orders.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import pe.edu.textil.cloth_shop_api.orders.entity.IdempotencyRecord;
import pe.edu.textil.cloth_shop_api.orders.repository.IdempotencyRecordRepository;

import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final IdempotencyRecordRepository repository;
    private final ObjectMapper objectMapper;
    private final PlatformTransactionManager transactionManager;

    public record ClaimResult(boolean claimedByCurrentRequest, IdempotencyRecord record) {}

    public ClaimResult tryClaim(String operationName, String key, String fingerprint) {
        TransactionTemplate newTx = new TransactionTemplate(transactionManager);
        newTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        try {
            IdempotencyRecord created = newTx.execute(status -> {
                Instant expiresAt = Instant.now().plus(Duration.ofHours(24));
                return repository.saveAndFlush(
                        IdempotencyRecord.pending(operationName, key, fingerprint, expiresAt)
                );
            });
            return new ClaimResult(true, created);
        } catch (DataIntegrityViolationException ex) {
            IdempotencyRecord existing = repository
                    .findByOperationNameAndIdempotencyKey(operationName, key)
                    .orElseThrow();

            if (existing.getExpiresAt().isBefore(Instant.now())){
                newTx.executeWithoutResult(status -> {
                    repository.deleteByOperationNameAndIdempotencyKey(operationName, key);
                    repository.flush();
                });
                IdempotencyRecord recreated = newTx.execute(status -> {
                    Instant expiresAt = Instant.now().plus(Duration.ofHours(24));
                    return repository.saveAndFlush(
                        IdempotencyRecord.pending(operationName, key, fingerprint, expiresAt)
                    );
                });
                return new ClaimResult(true, recreated);
            }

            return new ClaimResult(false, existing);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markCompleted(UUID recordId, int status, Object body) {
        IdempotencyRecord record = repository.findById(recordId).orElseThrow();
        record.markCompleted(status, toJson(body));
        repository.save(record);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void release(String operationName, String key) {
        repository.deleteByOperationNameAndIdempotencyKey(operationName, key);
    }

    public String fingerprint(Object payload) {
        try {
            byte[] jsonBytes = objectMapper.writeValueAsBytes(payload);
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(jsonBytes);
            return HexFormat.of().formatHex(hash);
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo calcular la huella de la petición", ex);
        }
    }

    public <T> T deserialize(String json, Class<T> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo leer la respuesta guardada", ex);
        }
    }

    private String toJson(Object body) {
        try {
            return objectMapper.writeValueAsString(body);
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo serializar la respuesta", ex);
        }
    }

    @org.springframework.scheduling.annotation.Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void purgeExpiredRecords(){
        repository.deleteExpiredBefore(Instant.now());
    }
}