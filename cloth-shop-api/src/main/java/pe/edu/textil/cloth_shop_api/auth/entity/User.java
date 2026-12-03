package pe.edu.textil.cloth_shop_api.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import pe.edu.textil.cloth_shop_api.common.entity.BaseEntity;


@Entity 
@Table (name="users")
@Getter
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 

public class User extends BaseEntity {
    
    //Correo
    @Column(nullable=false, unique=true, length=120)
    private String email;

    //Contraseña
    @Column (nullable = false)
    private String password;

    //Nombre completo
    @Column (name="full_name",nullable = false,length = 150)
    private String fullName;

    @Column(length=20)
    private String phone;

    @Enumerated (EnumType.STRING)
    @Column (name="role",nullable = false, length = 20)
    private Role role;
    
}
