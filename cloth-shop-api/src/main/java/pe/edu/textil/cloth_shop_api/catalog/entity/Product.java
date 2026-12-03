package pe.edu.textil.cloth_shop_api.catalog.entity;

import jakarta.persistence.*;
import lombok.*;
import pe.edu.textil.cloth_shop_api.common.entity.BaseEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity 
@Table(name="products")
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
public class Product extends BaseEntity {
    
    @Column(nullable=false, length=150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable=false, precision=10, scale=2)
    private BigDecimal price; //Precio en soles

    @Column(name="image_url",nullable=false ,length=500)
    private String imageUrl;

    @Builder.Default
    @Column(nullable=false)
    private Boolean active = true; 

    @OneToMany(mappedBy="product", cascade=CascadeType.ALL, orphanRemoval=true)
    @Builder.Default
    private List<ProductVariant> variants = new ArrayList<>();
}