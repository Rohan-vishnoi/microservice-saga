package microservicesaga.orderservice.repository;

import microservicesaga.orderservice.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderRepository extends JpaRepository<PurchaseOrder, UUID> {}