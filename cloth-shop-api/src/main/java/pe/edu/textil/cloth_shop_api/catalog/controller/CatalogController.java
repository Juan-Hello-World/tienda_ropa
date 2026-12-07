package pe.edu.textil.cloth_shop_api.catalog.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.textil.cloth_shop_api.catalog.dto.CreateProductRequest;
import pe.edu.textil.cloth_shop_api.catalog.dto.ProductResponse;
import pe.edu.textil.cloth_shop_api.catalog.service.CatalogService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getCatalog() {
        return ResponseEntity.ok(catalogService.getActiveCatalog());
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.createProduct(request));
    }
}