package pe.edu.textil.cloth_shop_api.orders.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page; 
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import pe.edu.textil.cloth_shop_api.common.exception.IdempotencyInFlightException;
import pe.edu.textil.cloth_shop_api.common.exception.IdempotencyMismatchException;
import pe.edu.textil.cloth_shop_api.common.exception.MissingIdempotencyKeyException;
import pe.edu.textil.cloth_shop_api.orders.dto.CreateOrderRequest;
import pe.edu.textil.cloth_shop_api.orders.dto.OrderResponse;
import pe.edu.textil.cloth_shop_api.orders.entity.IdempotencyRecord;
import pe.edu.textil.cloth_shop_api.orders.entity.OrderStatus;
import pe.edu.textil.cloth_shop_api.orders.service.IdempotencyService;
import pe.edu.textil.cloth_shop_api.orders.service.OrderService;
import pe.edu.textil.cloth_shop_api.security.UserPrincipal;

import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final IdempotencyService idempotencyService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateOrderRequest request) {

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new MissingIdempotencyKeyException();
        }

        String operation = "POST /api/v1/orders";
        String cleanKey = idempotencyKey.trim();
        String fingerprint = idempotencyService.fingerprint(request);

        var claim = idempotencyService.tryClaim(operation, cleanKey, fingerprint);
        IdempotencyRecord record = claim.record();

        if (!claim.claimedByCurrentRequest()) {
            if (!record.getFingerprint().equals(fingerprint)) {
                throw new IdempotencyMismatchException();
            }
            if (record.getState() == IdempotencyRecord.RecordState.PENDING) {
                throw new IdempotencyInFlightException();
            }
            OrderResponse cached = idempotencyService.deserialize(record.getResponseBody(), OrderResponse.class);
            return ResponseEntity.status(record.getResponseStatus())
                    .header("Idempotent-Replayed", "true")
                    .body(cached);
        }

        try {
            UUID userId = (principal != null) ? principal.getId() : null;
            OrderResponse created = orderService.processOrder(request, userId);
            idempotencyService.markCompleted(record.getId(), HttpStatus.CREATED.value(), created);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception ex) {
            // Libera la clave para permitir reintentos si falló por stock, BD o error transitorio
            idempotencyService.release(operation, cleanKey);
            throw ex;
        }
    }

    @GetMapping("/my-orders")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<OrderResponse>> getMyOrders(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(orderService.getMyOrders(principal.getId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OrderResponse> getOrderById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        boolean isAdmin = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return ResponseEntity.ok(orderService.getOrderById(id, principal.getId(), isAdmin));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Page<OrderResponse>> getOrders(
        @RequestParam(required = false) OrderStatus status,
        @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(orderService.getOrders(status, pageable));
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<OrderResponse> approveOrder(@PathVariable UUID id) {
        return ResponseEntity.ok(orderService.approveOrder(id));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable UUID id) {
        return ResponseEntity.ok(orderService.cancelOrder(id));
    }

    @GetMapping("/export")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<byte[]> exportOrders( @RequestParam(required = false) OrderStatus status){
        byte[] bytes = orderService.exportOrdersToExcel(status);
        return ResponseEntity.ok()
            .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=pedidos.xlsx")
            .contentType(org.springframework.http.MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            )).body(bytes);
    }
    
    
}