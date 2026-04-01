package techgroup.techartifcat.dto.paginationdto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Cursor {
    private Double lastPrice;
    private Long lastId;
}
