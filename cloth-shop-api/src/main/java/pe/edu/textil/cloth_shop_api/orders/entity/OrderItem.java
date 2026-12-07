package pe.edu.textil.cloth_shop_api.orders.entity;

import jakarta.persistence.*;
import lombok.*;
import pe.edu.textil.cloth_shop_api.catalog.entity.ProductVariant;
import pe.edu.textil.cloth_shop_api.common.entity.BaseEntity;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem extends BaseEntity {

    //ID del Pedido
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;


    //ID de la variante del producto (S,M,L,XL)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    //Título del producto
    @Column(name = "product_title", nullable = false, length = 150)
    private String productTitle;

    //Talla del producto
    @Column(nullable = false, length = 10)
    private String size;

    //Precio unitario del producto
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    //Cantidad del producto
    @Column(nullable = false)
    private Integer quantity;
}