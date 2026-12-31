package rs.raf.user.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.raf.user.dto.*;
import rs.raf.user.service.AccountService;
import rs.raf.user.service.UserService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AccountService accountService;
    private final UserService userService;

    public AuthController(AccountService accountService, UserService userService) {
        this.accountService = accountService;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@RequestBody @Valid UserCreateDto dto) {
        return new ResponseEntity<>(userService.register(dto), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody @Valid LoginRequestDto dto) {
        return ResponseEntity.ok(userService.login(dto));
    }

    @GetMapping("/activate")
    public String activate(@RequestParam String token) {
        accountService.activate(token);
        return "Nalog je aktiviran.";
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestBody @Valid ForgotPasswordDto dto) {
        accountService.forgotPassword(dto.email());
        // ista poruka i kad email ne postoji
        return "Ako nalog postoji, poslat je email.";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestBody @Valid ResetPasswordDto dto) {
        accountService.resetPassword(dto.token(), dto.newPassword());
        return "Lozinka je promenjena.";
    }
}