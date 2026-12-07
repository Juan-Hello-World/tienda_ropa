package pe.edu.textil.cloth_shop_api.orders.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.textil.cloth_shop_api.orders.entity.Order;

import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
}