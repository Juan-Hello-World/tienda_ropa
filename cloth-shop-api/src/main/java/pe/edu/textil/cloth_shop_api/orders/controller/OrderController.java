package pe.edu.textil.cloth_shop_api.orders.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.textil.cloth_shop_api.orders.dto.CreateOrderRequest;
import pe.edu.textil.cloth_shop_api.orders.dto.OrderResponse;
import pe.edu.textil.cloth_shop_api.orders.entity.OrderStatus;
import pe.edu.textil.cloth_shop_api.orders.service.OrderService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.processOrder(request));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getOrders(@RequestParam(required = false) OrderStatus status) {
        return ResponseEntity.ok(orderService.getOrders(status));
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<OrderResponse> approveOrder(@PathVariable UUID id) {
        return ResponseEntity.ok(orderService.approveOrder(id));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable UUID id) {
        return ResponseEntity.ok(orderService.cancelOrder(id));
    }
}