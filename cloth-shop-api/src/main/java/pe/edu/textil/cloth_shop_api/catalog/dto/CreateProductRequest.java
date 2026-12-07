package pe.edu.textil.cloth_shop_api.catalog.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record CreateProductRequest(
    @NotBlank(message = "El título es obligatorio")
    @Size(max = 150, message = "El título no puede superar los 150 caracteres")
    String title,

    String description,

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.10", message = "El precio debe ser mayor a 0")
    BigDecimal price,

    @NotBlank(message = "La URL de la imagen es obligatoria")
    @Size(max = 500)
    String imageUrl,

    @NotEmpty(message = "Debe incluir al menos una talla con stock")
    @Valid
    List<VariantRequest> variants
) {
    public record VariantRequest(
        @NotBlank(message = "La talla es obligatoria")
        @Size(max = 10)
        String size,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock
    ) {}
}