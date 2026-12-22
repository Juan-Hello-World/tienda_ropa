package pe.edu.textil.cloth_shop_api.notifications.event;

import pe.edu.textil.cloth_shop_api.orders.entity.PaymentMethod;
import java.math.BigDecimal;
import java.util.UUID;

public record OrderCreatedEvent(
    UUID orderId,
    String customerName,
    String customerEmail,
    BigDecimal total,
    PaymentMethod paymentMethod,
    String yapeApprovalCode
) {}