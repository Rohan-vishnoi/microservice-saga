package microservicesaga.inventoryservice.repository;

import microservicesaga.inventoryservice.entity.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<InventoryItem,Integer> {
}
