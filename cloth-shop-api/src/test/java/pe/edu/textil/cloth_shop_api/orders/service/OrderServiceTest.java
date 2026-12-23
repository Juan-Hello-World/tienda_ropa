package pe.edu.textil.cloth_shop_api.orders.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import pe.edu.textil.cloth_shop_api.auth.entity.User;
import pe.edu.textil.cloth_shop_api.auth.repository.UserRepository;
import pe.edu.textil.cloth_shop_api.catalog.entity.Product;
import pe.edu.textil.cloth_shop_api.catalog.entity.ProductVariant;
import pe.edu.textil.cloth_shop_api.catalog.repository.ProductVariantRepository;
import pe.edu.textil.cloth_shop_api.orders.dto.CreateOrderRequest;
import pe.edu.textil.cloth_shop_api.orders.entity.Order;
import pe.edu.textil.cloth_shop_api.orders.entity.PaymentMethod;
import pe.edu.textil.cloth_shop_api.orders.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private ProductVariantRepository variantRepository;
    @Mock private UserRepository userRepository;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private OrderService orderService;

    @Test
    void processOrder_throwsWhenStockInsufficient() {
        UUID variantId = UUID.randomUUID();
        Product product = Product.builder()
                .title("Polo Básico")
                .price(new BigDecimal("49.90"))
                .build();
        ProductVariant variant = ProductVariant.builder()
                .product(product)
                .size("M")
                .stock(1)
                .build();
        variant.setId(variantId);

        when(variantRepository.findByIdWithLock(variantId)).thenReturn(Optional.of(variant));

        CreateOrderRequest request = new CreateOrderRequest(
                "Lucía Torres", "987654321", "Av. Brasil 1450", "Jesús María", null,
                PaymentMethod.YAPE, "458",
                List.of(new CreateOrderRequest.ItemRequest(variantId, 3))
        );

        assertThrows(IllegalStateException.class, () -> orderService.processOrder(request, null));
    }

    @Test
    void processOrder_throwsWhenYapeCodeIsNotThreeDigits() {
        CreateOrderRequest request = new CreateOrderRequest(
                "Lucía Torres", "987654321", "Av. Brasil 1450", "Jesús María", null,
                PaymentMethod.YAPE, "12",
                List.of(new CreateOrderRequest.ItemRequest(UUID.randomUUID(), 1))
        );

        assertThrows(IllegalArgumentException.class, () -> orderService.processOrder(request, null));
    }

    @Test
    void getOrderById_throwsAccessDeniedForDifferentCustomer() {
        UUID orderId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();

        User owner = User.builder().email("dueno@correo.com").build();
        owner.setId(ownerId);

        Order order = Order.builder().user(owner).build();
        order.setId(orderId);

        when(orderRepository.findByIdWithItems(orderId)).thenReturn(Optional.of(order));

        assertThrows(AccessDeniedException.class, () -> orderService.getOrderById(orderId, otherUserId, false));
    }
}