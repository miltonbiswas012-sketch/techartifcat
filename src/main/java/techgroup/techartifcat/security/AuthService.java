package techgroup.techartifcat.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import techgroup.techartifcat.dto.LoginRequestDto;
import techgroup.techartifcat.dto.LoginResponseDto;
import techgroup.techartifcat.dto.SignUpRequestDto;
import techgroup.techartifcat.dto.SignupResponseDto;
import techgroup.techartifcat.entity.UserEntity;
import techgroup.techartifcat.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AuthUtil authUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginResponseDto login(LoginRequestDto loginRequestDto) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequestDto.getUsername(), loginRequestDto.getPassword())
        );

        UserEntity user = (UserEntity) authentication.getPrincipal();

        String token = authUtil.generateAccessToken(user);

        return new LoginResponseDto(token, user.getId());
    }

    public UserEntity signUpInternal(SignUpRequestDto signupRequestDto) {
        UserEntity user = userRepository.findByUsername(signupRequestDto.getUsername()).orElse(null);

        if (user != null) throw new IllegalArgumentException("User already exists");

        user = UserEntity.builder()
                .username(signupRequestDto.getUsername())
                .password(passwordEncoder.encode(signupRequestDto.getPassword()))
                .email(signupRequestDto.getEmail())
                //.roles(signupRequestDto.getRoles()) // Role.PATIENT
                .build();

        user = userRepository.save(user);
        return user;
    }

    // login controller
    public SignupResponseDto signup(SignUpRequestDto signupRequestDto) {
        UserEntity user = signUpInternal(signupRequestDto);
        return new SignupResponseDto(user.getId(), user.getUsername());
    }
}


















