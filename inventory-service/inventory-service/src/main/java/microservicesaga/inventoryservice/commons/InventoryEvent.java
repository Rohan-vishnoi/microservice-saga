package microservicesaga.inventoryservice.commons;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventoryEvent {
    private UUID orderId;
    private String status; // SUCCESS, FAILED
}