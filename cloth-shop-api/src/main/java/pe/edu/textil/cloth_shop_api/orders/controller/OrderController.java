package pe.edu.textil.cloth_shop_api.orders.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.textil.cloth_shop_api.orders.dto.CreateOrderRequest;
import pe.edu.textil.cloth_shop_api.orders.dto.OrderResponse;
import pe.edu.textil.cloth_shop_api.orders.service.OrderService;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.processOrder(request));
    }
}