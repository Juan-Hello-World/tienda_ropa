package pe.edu.textil.cloth_shop_api.orders.dto;

import pe.edu.textil.cloth_shop_api.orders.entity.OrderStatus;
import pe.edu.textil.cloth_shop_api.orders.entity.PaymentMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
    UUID id,
    OrderStatus status,
    PaymentMethod paymentMethod,
    String customerName,
    String phone,
    String shippingAddress,
    String district,
    String yapeApprovalCode,
    BigDecimal total,
    Instant createdAt,
    List<OrderItemDto> items
) {
    public record OrderItemDto(
        String productTitle,
        String size,
        BigDecimal unitPrice,
        Integer quantity
    ) {}
}