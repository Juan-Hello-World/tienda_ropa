package pe.edu.textil.cloth_shop_api.orders.entity;


import jakarta.persistence.*;
import lombok.*;
import pe.edu.textil.cloth_shop_api.auth.entity.User;
import pe.edu.textil.cloth_shop_api.common.entity.BaseEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Order extends BaseEntity {
    
    //Usuario
    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn (name="user_id",nullable = false)
    private User user;

    //Estado del pedido
    @Enumerated (EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status;

    //Método de Pago
    @Enumerated (EnumType.STRING)
    @Column(name="payment_method",nullable = false, length = 20)
    private PaymentMethod paymentMethod;

    //Nombre del cliente
    @Column(name= "customer_name",nullable = false, length = 150)
    private String customerName;

    //Telefono
    @Column(nullable=false, length = 20)
    private String phone;

    //Dirección
    @Column (name = "address",nullable = false, columnDefinition = "TEXT")
    private String address;

    //Distrito
    @Column (nullable=false, length =100)
    private String district;

    //Referencia de la dirección (Opcional)
    @Column(columnDefinition = "TEXT")
    private String reference;



    //Desglose de importes
    @Column (nullable=false,precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column (name="delivery_fee",nullable=false,precision = 10, scale = 2)
    private BigDecimal deliveryFee;

    @Column(nullable = false, precision = 10, scale=2)
    private BigDecimal total;


    //Datos según métodos de pago

    @Column(name="yape_approval_code", length =20)
    private String yapeApprovalCode;

    @Column (name="card_last_four_digits", length = 4)
    private String cardLastFourDigits;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

}
