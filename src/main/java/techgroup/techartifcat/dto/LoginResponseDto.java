package techgroup.techartifcat.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class LoginResponseDto {
    String jwt;
    //long userId;
    private String username;
}
