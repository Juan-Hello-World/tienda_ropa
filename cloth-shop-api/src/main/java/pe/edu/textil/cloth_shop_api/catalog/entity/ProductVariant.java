package pe.edu.textil.cloth_shop_api.catalog.entity;

import jakarta.persistence.*;
import lombok.*;
import pe.edu.textil.cloth_shop_api.common.entity.BaseEntity;

@Entity 
@Table (name="product_variants", uniqueConstraints = {@UniqueConstraint(columnNames = {"product_id", "size"})})
@Getter
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
public class ProductVariant extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="product_id",nullable=false)
    private Product product;

    @Column(nullable=false, length=10)
    private String size; //Talla S, M, L, XL

    @Column(nullable=false)
    private Integer stock;
}