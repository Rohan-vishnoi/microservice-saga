package microservicesaga.paymentservice.service;

import jakarta.annotation.PostConstruct;
import microservicesaga.paymentservice.Repository.UserBalanceRepository;
import microservicesaga.paymentservice.commons.OrderEvent;
import microservicesaga.paymentservice.entity.UserBalance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private UserBalanceRepository repository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @PostConstruct
    public void init() {
        repository.save(new UserBalance(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), 1000.0));
    }

    @KafkaListener(topics = "payment-compensate", groupId = "payment-group")
    public void compensatePayment(OrderEvent event) {
        UserBalance user = repository.findById(event.getUserId()).orElse(null);
        if (user != null) {
            user.setBalance(user.getBalance() + event.getPrice());
            repository.save(user);
            System.out.println("payment Refunded for Order" + event.getOrderId());
        }
    }
}

