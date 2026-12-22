package rs.raf.user.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.raf.user.dto.*;
import rs.raf.user.security.CheckSecurity;
import rs.raf.user.security.TokenService;
import rs.raf.user.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final TokenService tokenService;

    public UserController(UserService userService, TokenService tokenService) {
        this.userService = userService;
        this.tokenService = tokenService;
    }

    /** Registracija (bez tokena). */
    @PostMapping
    public ResponseEntity<UserDto> register(@RequestBody @Valid UserCreateDto dto) {
        return new ResponseEntity<>(userService.register(dto), HttpStatus.CREATED);
    }

    /** Login (bez tokena), vraca JWT. */
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody @Valid LoginRequestDto dto) {
        return ResponseEntity.ok(userService.login(dto));
    }

    /** Podaci ulogovanog korisnika. */
    @GetMapping("/me")
    @CheckSecurity(roles = {"ROLE_USER", "ROLE_OPERATOR", "ROLE_ADMIN"})    public ResponseEntity<UserDto> me(@RequestHeader("Authorization") String authorization) {
        Long id = Long.valueOf(tokenService.parseToken(authorization.substring(7)).getSubject());
        return ResponseEntity.ok(userService.findById(id));
    }

    /** Samo admin. */
    @GetMapping
    @CheckSecurity(roles = {"ROLE_ADMIN"})
    public ResponseEntity<List<UserDto>> getAll() {
        return ResponseEntity.ok(userService.findAll());
    }
}
