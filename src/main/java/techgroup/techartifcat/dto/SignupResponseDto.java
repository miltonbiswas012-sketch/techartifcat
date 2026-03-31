package techgroup.techartifcat.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class SignupResponseDto {
    private long id;
    private String username;
}
