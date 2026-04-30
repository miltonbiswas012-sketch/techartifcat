package techgroup.techartifcat.dto.order;


import lombok.*;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequestDto {
    private Long orderId;
    private String productName;
    private int quantity;
    private double price;
}
