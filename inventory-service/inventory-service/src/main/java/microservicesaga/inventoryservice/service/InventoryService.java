package microservicesaga.inventoryservice.service;

import jakarta.annotation.PostConstruct;
import microservicesaga.inventoryservice.commons.InventoryEvent;
import microservicesaga.inventoryservice.commons.OrderEvent;
import microservicesaga.inventoryservice.entity.InventoryItem;
import microservicesaga.inventoryservice.repository.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {

    @Autowired
    private InventoryRepository repository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @PostConstruct
    public void init() {
        // Seed Product: ID = 101, Stock = 10
        repository.save(new InventoryItem(101, 10));
    }

    @KafkaListener(topics = "inventory-deduct", groupId = "inventory-group")
    public void deductInventory(OrderEvent event) {
        InventoryItem item = repository.findById(event.getProductId()).orElse(null);
        InventoryEvent invEvent = new InventoryEvent(event.getOrderId(), "FAILED");

        if (item != null && item.getQuantity() >= event.getQuantity()) {
            item.setQuantity(item.getQuantity() - event.getQuantity());
            repository.save(item);
            invEvent.setStatus("SUCCESS");
        }

        kafkaTemplate.send("inventory-updates", invEvent);
    }
}