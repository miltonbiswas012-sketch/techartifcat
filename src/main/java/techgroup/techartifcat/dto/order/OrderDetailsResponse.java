package techgroup.techartifcat.dto.order;

import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@Builder
public class OrderDetailsResponse {
    private Long orderId;
    private String productName;
    private int quantity;
    private double price;
}
