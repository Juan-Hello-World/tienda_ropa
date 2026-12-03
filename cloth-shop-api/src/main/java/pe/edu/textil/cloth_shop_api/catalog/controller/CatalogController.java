package pe.edu.textil.cloth_shop_api.catalog.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import pe.edu.textil.cloth_shop_api.catalog.dto.ProductResponse;
import pe.edu.textil.cloth_shop_api.catalog.repository.ProductRepository;


import java.util.List;


@RestController 
@RequestMapping ("/api/v1/products")
@RequiredArgsConstructor 
public class CatalogController {

    private final ProductRepository productRepository;

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getCatalog() {
        var products = productRepository.findByActiveTrue().stream()
        .map(p-> new ProductResponse(
            p.getId(),
            p.getTitle(),
            p.getDescription(),
            p.getPrice(),
            p.getImageUrl(),
            p.getVariants().stream() .map(v -> new ProductResponse.VariantDto(v.getId(), v.getSize(), v.getStock())) .toList() )) .toList();
        return ResponseEntity.ok(products);
    }
    
}


