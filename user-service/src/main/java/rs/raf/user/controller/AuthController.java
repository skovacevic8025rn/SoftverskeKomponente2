package rs.raf.user.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import rs.raf.user.dto.ForgotPasswordDto;
import rs.raf.user.dto.ResetPasswordDto;
import rs.raf.user.service.AccountService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AccountService accountService;

    public AuthController(AccountService accountService) {
        this.accountService = accountService;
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