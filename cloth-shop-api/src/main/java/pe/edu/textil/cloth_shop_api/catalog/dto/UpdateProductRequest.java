package pe.edu.textil.cloth_shop_api.catalog.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record UpdateProductRequest(
    @DecimalMin(value = "0.10", message = "El precio debe ser mayor a 0")
    BigDecimal price,

    Boolean active,

    @Valid
    List<VariantStockUpdate> variants
) {
    public record VariantStockUpdate(
        @NotNull(message = "El id de la variante es obligatorio")
        UUID variantId,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock
    ) {}
}