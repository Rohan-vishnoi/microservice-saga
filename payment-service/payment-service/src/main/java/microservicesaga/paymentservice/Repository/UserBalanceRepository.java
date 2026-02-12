package microservicesaga.paymentservice.Repository;

import microservicesaga.paymentservice.entity.UserBalance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserBalanceRepository extends JpaRepository<UserBalance, UUID> {
}
