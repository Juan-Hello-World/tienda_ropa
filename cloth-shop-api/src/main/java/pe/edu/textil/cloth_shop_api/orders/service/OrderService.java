package pe.edu.textil.cloth_shop_api.orders.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.textil.cloth_shop_api.catalog.entity.ProductVariant;
import pe.edu.textil.cloth_shop_api.catalog.repository.ProductVariantRepository;
import pe.edu.textil.cloth_shop_api.orders.dto.CreateOrderRequest;
import pe.edu.textil.cloth_shop_api.orders.dto.OrderResponse;
import pe.edu.textil.cloth_shop_api.orders.entity.*;
import pe.edu.textil.cloth_shop_api.orders.repository.OrderRepository;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductVariantRepository variantRepository;

    @Transactional
    public OrderResponse processOrder(CreateOrderRequest request) {
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal deliveryFee = new BigDecimal("10.00"); // Tarifa de envío a domicilio

        Order order = Order.builder()
                .customerName(request.customerName())
                .phone(request.phone())
                .shippingAddress(request.shippingAddress())
                .district(request.district())
                .reference(request.reference())
                .paymentMethod(request.paymentMethod())
                .deliveryFee(deliveryFee)
                .build();

        if (request.paymentMethod() == PaymentMethod.YAPE) {
            if (request.yapeApprovalCode() == null || request.yapeApprovalCode().isBlank()) {
                throw new IllegalArgumentException("El código de aprobación de Yape es obligatorio.");
            }
            order.setYapeApprovalCode(request.yapeApprovalCode());
            order.setStatus(OrderStatus.PENDING_PAYMENT);
        } else {
            // Tarjeta (como en la pasarela de la captura)
            String last4 = (request.cardNumber() != null && request.cardNumber().length() >= 4)
                    ? request.cardNumber().substring(request.cardNumber().length() - 4)
                    : "0000";
            order.setCardLastFour(last4);
            order.setStatus(OrderStatus.PAID);
        }

        // Iterar ítems y descontar stock bloqueado
        for (var itemReq : request.items()) {
            ProductVariant variant = variantRepository.findByIdWithLock(itemReq.variantId())
                    .orElseThrow(() -> new IllegalArgumentException("Prenda no encontrada"));

            if (variant.getStock() < itemReq.quantity()) {
                throw new IllegalStateException("Stock insuficiente para: " + variant.getProduct().getTitle() + " Talla: " + variant.getSize());
            }

            // Descuento de inventario
            variant.setStock(variant.getStock() - itemReq.quantity());

            BigDecimal itemTotal = variant.getProduct().getPrice().multiply(BigDecimal.valueOf(itemReq.quantity()));
            subtotal = subtotal.add(itemTotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .variant(variant)
                    .productTitle(variant.getProduct().getTitle())
                    .size(variant.getSize())
                    .unitPrice(variant.getProduct().getPrice())
                    .quantity(itemReq.quantity())
                    .build();

            order.getItems().add(orderItem);
        }

        order.setSubtotal(subtotal);
        order.setTotal(subtotal.add(deliveryFee));

        Order saved = orderRepository.save(order);

        return new OrderResponse(
                saved.getId(),
                saved.getStatus(),
                saved.getPaymentMethod(),
                saved.getCustomerName(),
                saved.getShippingAddress(),
                saved.getTotal(),
                saved.getCreatedAt()
        );
    }
}