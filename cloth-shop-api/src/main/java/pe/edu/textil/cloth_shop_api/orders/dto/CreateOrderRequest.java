package pe.edu.textil.cloth_shop_api.orders.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import pe.edu.textil.cloth_shop_api.orders.entity.PaymentMethod;

import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(
    @NotBlank(message = "Nombre es requerido")
    String customerName,

    @NotBlank(message = "Teléfono es requerido")
    String phone,

    @NotBlank(message = "Dirección es requerida")
    String shippingAddress,

    @NotBlank(message = "Distrito es requerido")
    String district,

    String reference,

    @NotNull(message = "Método de pago requerido")
    PaymentMethod paymentMethod,

    String yapeApprovalCode, // Obligatorio si paymentMethod es YAPE

    // Campos de la pasarela de tarjeta (como en la captura)
    String cardNumber,
    String cardHolder,

    @NotEmpty(message = "El carrito no puede estar vacío")
    @Valid
    List<ItemRequest> items
) {
    public record ItemRequest(
        @NotNull UUID variantId,
        @Positive int quantity
    ) {}
}