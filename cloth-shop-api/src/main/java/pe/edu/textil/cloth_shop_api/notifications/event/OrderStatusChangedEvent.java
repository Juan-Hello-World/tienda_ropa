package pe.edu.textil.cloth_shop_api.notifications.event;

import pe.edu.textil.cloth_shop_api.orders.entity.OrderStatus;
import java.math.BigDecimal;
import java.util.UUID;

public record OrderStatusChangedEvent(
    UUID orderId,
    String customerName,
    String customerEmail,
    OrderStatus newStatus,
    BigDecimal total
) {}