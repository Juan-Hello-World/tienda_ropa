package pe.edu.textil.cloth_shop_api.orders.dto;

import pe.edu.textil.cloth_shop_api.orders.entity.OrderStatus;
import pe.edu.textil.cloth_shop_api.orders.entity.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
    UUID id,
    OrderStatus status,
    PaymentMethod paymentMethod,
    String customerName,
    String shippingAddress,
    BigDecimal total,
    Instant createdAt
) {}