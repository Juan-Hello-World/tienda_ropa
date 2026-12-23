package pe.edu.textil.cloth_shop_api.orders.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.textil.cloth_shop_api.auth.repository.UserRepository;
import pe.edu.textil.cloth_shop_api.catalog.entity.ProductVariant;
import pe.edu.textil.cloth_shop_api.catalog.repository.ProductVariantRepository;
import pe.edu.textil.cloth_shop_api.notifications.event.OrderCreatedEvent;
import pe.edu.textil.cloth_shop_api.notifications.event.OrderStatusChangedEvent;
import pe.edu.textil.cloth_shop_api.orders.dto.CreateOrderRequest;
import pe.edu.textil.cloth_shop_api.orders.dto.OrderResponse;
import pe.edu.textil.cloth_shop_api.orders.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pe.edu.textil.cloth_shop_api.auth.entity.User;
import pe.edu.textil.cloth_shop_api.orders.repository.OrderRepository;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;        
import java.math.BigDecimal;

import java.util.List;
import java.util.UUID;
import java.util.Comparator;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductVariantRepository variantRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public OrderResponse processOrder(CreateOrderRequest request, UUID userId) {
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal deliveryFee = new BigDecimal("10.00");

        User user = (userId!=null) 
            ? userRepository.findById(userId).orElse(null):null;

        Order order = Order.builder()
                .user(user)
                .customerName(request.customerName())
                .phone(request.phone())
                .shippingAddress(request.shippingAddress())
                .district(request.district())
                .reference(request.reference())
                .paymentMethod(request.paymentMethod())
                .deliveryFee(deliveryFee)
                .build();

        
        if (request.paymentMethod() == PaymentMethod.YAPE){
            String code = request.yapeApprovalCode() != null ? request.yapeApprovalCode().trim() : "";
            if (!code.matches("^\\d{3}$")){
                throw new IllegalArgumentException("El código de seguridad de Yape debe tener exactamente 3 dígitos.");
            }
            order.setYapeApprovalCode(code);
            order.setStatus(OrderStatus.PENDING_PAYMENT);
        } else if (request.paymentMethod() == PaymentMethod.PLIN){
            order.setStatus(OrderStatus.PENDING_PAYMENT);
        } else {
            throw new IllegalArgumentException("Método de pago no soportado.");
        }

        var sortedItems = request.items().stream()
                .sorted(Comparator.comparing(CreateOrderRequest.ItemRequest::variantId))
                .toList();

        for (var itemReq : sortedItems) {
            ProductVariant variant = variantRepository.findByIdWithLock(itemReq.variantId())
                    .orElseThrow(() -> new IllegalArgumentException("Prenda no encontrada"));

            if (variant.getStock() < itemReq.quantity()) {
                throw new IllegalStateException("Stock insuficiente para: " + variant.getProduct().getTitle() + " Talla: " + variant.getSize());
            }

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

        String customerEmail = saved.getUser() != null ? saved.getUser().getEmail() : null;
        eventPublisher.publishEvent( new OrderCreatedEvent(
            saved.getId(), saved.getCustomerName(), customerEmail,
            saved.getTotal(), saved.getPaymentMethod(), saved.getYapeApprovalCode()
        ));
        
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrders(OrderStatus status, Pageable pageable) {
        Page<Order> orders = (status != null)
                ? orderRepository.findByStatusOrderByCreatedAtDesc(status, pageable)
                : orderRepository.findAllByOrderByCreatedAtDesc(pageable);

        return orders.map(this::toResponse);
    }

    @Transactional
    public OrderResponse approveOrder(UUID orderId) {
        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado"));

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new IllegalStateException("Solo se pueden aprobar pedidos en estado PENDING_PAYMENT");
        }
        order.setStatus(OrderStatus.PAID);
        Order saved = orderRepository.save(order);

        String customerEmail = (saved.getUser() != null) ? saved.getUser().getEmail() : null;
        eventPublisher.publishEvent(new OrderStatusChangedEvent(
            saved.getId(),
            saved.getCustomerName(),
            customerEmail,
            saved.getStatus(),
            saved.getTotal()
        ));

        return toResponse(saved);
    }

    @Transactional
    public OrderResponse cancelOrder(UUID orderId) {
        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado"));

        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("No se puede cancelar un pedido en estado " + order.getStatus());
        }

        var sortedItems = order.getItems().stream()
                .sorted(Comparator.comparing(item -> item.getVariant().getId()))
                .toList();

        for (OrderItem item : sortedItems) {
            ProductVariant variant = variantRepository.findByIdWithLock(item.getVariant().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Variante no encontrada"));
            variant.setStock(variant.getStock() + item.getQuantity());
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);

        String customerEmail = (saved.getUser() != null) ? saved.getUser().getEmail() : null;
        eventPublisher.publishEvent(new OrderStatusChangedEvent(
            saved.getId(),
            saved.getCustomerName(),
            customerEmail,
            saved.getStatus(),
            saved.getTotal()
        ));

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(UUID userId){
        return orderRepository.findByUserIdWithItemsOrderByCreatedAtDesc(userId).stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID orderId, UUID requesterId, boolean isAdmin){
        Order order = orderRepository.findByIdWithItems(orderId)
                    .orElseThrow(()-> new IllegalArgumentException("Pedido no encontrado"));
        
        boolean isOwner = order.getUser() != null && order.getUser().getId().equals(requesterId);
        if(!isAdmin && !isOwner){
            throw new AccessDeniedException("No tienes permiso para ver este pedido");
        }
        return toResponse(order);
    }

    //Exportación de ventas a Excel
    @Transactional(readOnly = true)
    public byte[] exportOrdersToExcel(OrderStatus status){
        List<Order> orders = (status != null)
            ? orderRepository.findByStatusWithItemsOrderByCreatedAtDesc(status)
            : orderRepository.findAllWithItemsOrderByCreatedAtDesc();

        try (var workbook = new org.apache.poi.xssf.streaming.SXSSFWorkbook(100);
             var out = new java.io.ByteArrayOutputStream()) {

                var sheet = workbook.createSheet("Pedidos");
                var header = sheet.createRow(0);
                String[] cols = {"ID", "Fecha", "Estado", "Método", "Cliente", "Teléfono", "Distrito", "Total (S/)", "Cód. Seguridad Yape"};
                for (int i = 0; i < cols.length; i++){
                    header.createCell(i).setCellValue(cols[i]);
                }

             int rowIndex = 1;
             for (Order o: orders){
                var row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(o.getId().toString());
                row.createCell(1).setCellValue(o.getCreatedAt().toString());
                row.createCell(2).setCellValue(o.getStatus().name());
                row.createCell(3).setCellValue(o.getPaymentMethod().name());
                row.createCell(4).setCellValue(o.getCustomerName());
                row.createCell(5).setCellValue(o.getPhone());
                row.createCell(6).setCellValue(o.getDistrict());
                row.createCell(7).setCellValue(o.getTotal().doubleValue());
                row.createCell(8).setCellValue(o.getYapeApprovalCode() != null ? o.getYapeApprovalCode(): "");
             }

             workbook.write(out);
             workbook.dispose();
             return out.toByteArray();
             } catch (Exception ex){
                throw new IllegalStateException("No se pudo generar el archivo Excel", ex);
             }
        
    }

    private OrderResponse toResponse(Order order) {
        List<OrderResponse.OrderItemDto> itemsDto = order.getItems().stream()
                .map(i -> new OrderResponse.OrderItemDto(
                        i.getProductTitle(),
                        i.getSize(),
                        i.getUnitPrice(),
                        i.getQuantity()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getStatus(),
                order.getPaymentMethod(),
                order.getCustomerName(),
                order.getPhone(),
                order.getShippingAddress(),
                order.getDistrict(),
                order.getYapeApprovalCode(),
                order.getTotal(),
                order.getCreatedAt(),
                itemsDto
        );
    }


}