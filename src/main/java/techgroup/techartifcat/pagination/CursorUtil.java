package techgroup.techartifcat.pagination;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import techgroup.techartifcat.dto.paginationdto.Cursor;

import java.util.Base64;

@Component
public class CursorUtil {

    @Autowired
    private static ObjectMapper objectMapper;

    public static String encode(Cursor cursor) {
        try {
            String json = objectMapper.writeValueAsString(cursor);
            return Base64.getEncoder().encodeToString(json.getBytes());
        } catch (Exception e) {
            throw new RuntimeException("Error encoding cursor");
        }
    }

    public static Cursor decode(String cursorStr) {
        try {
            byte[] decoded = Base64.getDecoder().decode(cursorStr);
            return objectMapper.readValue(decoded, Cursor.class);
        } catch (Exception e) {
            throw new RuntimeException("Invalid cursor");
        }
    }
}
