package pe.edu.textil.cloth_shop_api.catalog.dto;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;


public record ProductResponse(
    UUID id,
    String title,
    String description,
    BigDecimal price,
    String imageUrl,
    List<VariantDto> variants
) {

    public record VariantDto(
        UUID id,
        String size,
        Integer stock
    ) {}
}
