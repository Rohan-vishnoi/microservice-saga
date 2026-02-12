package microservicesaga.orderservice.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
@Table(name = "orders")
public class PurchaseOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private UUID userId;
    private Integer productId;
    private Double price;
    private Integer quantity;
    private String status; // CREATED, COMPLETED, CANCELLED
}