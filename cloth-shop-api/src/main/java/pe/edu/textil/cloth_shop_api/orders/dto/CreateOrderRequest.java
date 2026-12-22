package pe.edu.textil.cloth_shop_api.orders.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import pe.edu.textil.cloth_shop_api.orders.entity.PaymentMethod;

import java.util.List;
import java.util.UUID;

public record CreateOrderRequest(
    @NotBlank(message = "Nombre es requerido")
    @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
    String customerName,

    @NotBlank(message = "Teléfono es requerido")
    @Pattern(regexp = "^[0-9]{9,15}$", message = "El teléfono debe tener entre 9 y 15 dígitos")
    String phone,

    @NotBlank(message = "Dirección es requerida")
    @Size(max = 300, message = "La dirección es demasiado larga")
    String shippingAddress,

    @NotBlank(message = "Distrito es requerido")
    @Size(max = 100, message = "El distrito no puede superar los 100 caracteres")
    String district,

    @Size(max = 300, message = "La referencia no puede superar los 300 caracteres")
    String reference,

    @NotNull(message = "Método de pago requerido")
    PaymentMethod paymentMethod,

    @Size(max = 20)
    String yapeApprovalCode,

    String cardNumber,
    String cardHolder,

    @NotEmpty(message = "El carrito no puede estar vacío")
    @Valid
    List<ItemRequest> items
) {
    public record ItemRequest(
        @NotNull(message = "variantId es requerido") UUID variantId,
        @Positive(message = "La cantidad debe ser mayor a 0") int quantity
    ) {}
}