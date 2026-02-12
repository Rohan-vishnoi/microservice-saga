package microservicesaga.orderservice.service;

import microservicesaga.orderservice.commons.InventoryEvent;
import microservicesaga.orderservice.commons.OrderEvent;
import microservicesaga.orderservice.commons.PaymentEvent;
import microservicesaga.orderservice.entity.PurchaseOrder;
import microservicesaga.orderservice.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderSagaListener {

    @Autowired
    private OrderRepository repository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    // LISTENER 1: Payment Updates
    @KafkaListener(topics = "payment-updates", groupId = "order-group")
    public void handlePaymentUpdate(PaymentEvent event) {
        PurchaseOrder order = repository.findById(event.getOrderId()).orElseThrow();

        if ("SUCCESS".equals(event.getStatus())) {
            // Send to Inventory
            OrderEvent invEvent = new OrderEvent(order.getId(), order.getUserId(), order.getProductId(), order.getPrice(), order.getQuantity());
            kafkaTemplate.send("inventory-deduct", invEvent);
        } else {
            // Payment Failed -> Cancel Order
            order.setStatus("CANCELLED_PAYMENT_FAILED");
            repository.save(order);
        }
    }

    // LISTENER 2: Inventory Updates
    @KafkaListener(topics = "inventory-updates", groupId = "order-group")
    public void handleInventoryUpdate(InventoryEvent event) {
        PurchaseOrder order = repository.findById(event.getOrderId()).orElseThrow();

        if ("SUCCESS".equals(event.getStatus())) {
            order.setStatus("COMPLETED");
            repository.save(order);
        } else {
            // Inventory Failed -> Cancel Order & Compensate Payment
            order.setStatus("CANCELLED_INVENTORY_FAILED");
            repository.save(order);

            OrderEvent compEvent = new OrderEvent(order.getId(), order.getUserId(), order.getProductId(), order.getPrice(), order.getQuantity());
            kafkaTemplate.send("payment-compensate", compEvent);
        }
    }
}