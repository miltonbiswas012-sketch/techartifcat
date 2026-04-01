package techgroup.techartifcat.dto.order;

import lombok.*;

import java.util.List;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserOrderDetailsResponse {
    private String customerName;
    private List<OrderDetailsResponse> orderList;
}
