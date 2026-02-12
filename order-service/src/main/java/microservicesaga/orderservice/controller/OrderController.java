package microservicesaga.orderservice.controller;

import microservicesaga.orderservice.commons.OrderEvent;
import microservicesaga.orderservice.entity.PurchaseOrder;
import microservicesaga.orderservice.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderRepository repository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @PostMapping
    public PurchaseOrder createOrder(@RequestBody PurchaseOrder order) {
        order.setStatus("CREATED");
        order = repository.save(order);

        // Raise Event
        OrderEvent event = new OrderEvent(order.getId(), order.getUserId(), order.getProductId(), order.getPrice(), order.getQuantity());
        kafkaTemplate.send("order-created", event);

        return order;
    }
}