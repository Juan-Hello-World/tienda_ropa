package pe.edu.textil.cloth_shop_api.catalog.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.textil.cloth_shop_api.catalog.dto.CreateProductRequest;
import pe.edu.textil.cloth_shop_api.catalog.dto.ProductResponse;
import pe.edu.textil.cloth_shop_api.catalog.entity.Product;
import pe.edu.textil.cloth_shop_api.catalog.entity.ProductVariant;
import pe.edu.textil.cloth_shop_api.catalog.repository.ProductRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<ProductResponse> getActiveCatalog() {
        return productRepository.findByActiveTrue().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        Product product = Product.builder()
                .title(request.title().trim())
                .description(request.description())
                .price(request.price())
                .imageUrl(request.imageUrl().trim())
                .active(true)
                .build();

        List<ProductVariant> variants = request.variants().stream()
                .map(v -> ProductVariant.builder()
                        .product(product)
                        .size(v.size().trim().toUpperCase())
                        .stock(v.stock())
                        .build())
                .toList();

        product.getVariants().addAll(variants);
        Product saved = productRepository.save(product);

        return toResponse(saved);
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(
                p.getId(),
                p.getTitle(),
                p.getDescription(),
                p.getPrice(),
                p.getImageUrl(),
                p.getVariants().stream()
                        .map(v -> new ProductResponse.VariantDto(v.getId(), v.getSize(), v.getStock()))
                        .toList()
        );
    }
}