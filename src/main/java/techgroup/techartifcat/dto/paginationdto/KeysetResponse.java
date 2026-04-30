package techgroup.techartifcat.dto.paginationdto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class KeysetResponse<T> {
    private List<T> data;
    private String nextCursor;
}