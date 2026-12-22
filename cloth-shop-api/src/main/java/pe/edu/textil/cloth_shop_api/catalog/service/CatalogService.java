package pe.edu.textil.cloth_shop_api.catalog.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.textil.cloth_shop_api.catalog.dto.CreateProductRequest;
import pe.edu.textil.cloth_shop_api.catalog.dto.ProductResponse;
import pe.edu.textil.cloth_shop_api.catalog.dto.UpdateProductRequest;
import pe.edu.textil.cloth_shop_api.catalog.entity.Product;
import pe.edu.textil.cloth_shop_api.catalog.entity.ProductVariant;
import pe.edu.textil.cloth_shop_api.catalog.repository.ProductRepository;

import java.util.List;
import java.util.UUID;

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

    @Transactional
    public ProductResponse updateProduct(UUID productId, UpdateProductRequest request ){
        Product product = productRepository.findById(productId)
                        .orElseThrow(()-> new IllegalArgumentException("Producto No encontrado"));
        
        if (request.price() != null){
                product.setPrice(request.price());
        }
        if (request.active() != null){
                product.setActive(request.active());
        }
        if (request.variants() != null){
                for (var vReq : request.variants()){
                        ProductVariant variant = product.getVariants().stream()
                                        .filter(v -> v.getId().equals(vReq.variantId()))
                                        .findFirst()
                                        .orElseThrow(() -> new IllegalArgumentException("Variante no pertenece al producto"));
                        variant.setStock(vReq.stock());
                }
        }

        return toResponse(productRepository.save(product));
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