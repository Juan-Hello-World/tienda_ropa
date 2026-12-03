package pe.edu.textil.cloth_shop_api.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.textil.cloth_shop_api.catalog.entity.Product;

import java.util.List;
import java.util.UUID;  

@Repository 
public interface ProductRepository extends JpaRepository<Product, UUID> {
    //Trae los productos activos que tengan variantes cargadas (variantes son tamaños)
    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.variants WHERE p.active=true")
    List<Product> findByActiveTrue();
    
}