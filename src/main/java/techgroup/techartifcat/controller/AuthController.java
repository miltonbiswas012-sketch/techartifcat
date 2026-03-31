package techgroup.techartifcat.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import techgroup.techartifcat.dto.LoginRequestDto;
import techgroup.techartifcat.dto.LoginResponseDto;
import techgroup.techartifcat.dto.SignUpRequestDto;
import techgroup.techartifcat.dto.SignupResponseDto;
import techgroup.techartifcat.security.AuthService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto loginRequestDto) {
        return ResponseEntity.ok(authService.login(loginRequestDto));
    }

    @PostMapping("/signup")
    public ResponseEntity<SignupResponseDto> signup(@RequestBody SignUpRequestDto signupRequestDto) {
        log.info("Inside signup controller with request: {}", signupRequestDto);
        return ResponseEntity.ok(authService.signup(signupRequestDto));
    }
}
