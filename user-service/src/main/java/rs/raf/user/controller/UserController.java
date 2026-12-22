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

    @PostMapping
    public ResponseEntity<UserDto> register(@RequestBody @Valid UserCreateDto dto) {
        return new ResponseEntity<>(userService.register(dto), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody @Valid LoginRequestDto dto) {
        return ResponseEntity.ok(userService.login(dto));
    }

    @GetMapping("/me")
    @CheckSecurity
    public ResponseEntity<UserDto> me(@RequestHeader("Authorization") String authorization) {
        return ResponseEntity.ok(userService.findById(userId(authorization)));
    }

    @PutMapping("/me")
    @CheckSecurity
    public ResponseEntity<UserDto> update(@RequestHeader("Authorization") String authorization,
                                          @RequestBody @Valid UserUpdateDto dto) {
        return ResponseEntity.ok(userService.update(userId(authorization), dto));
    }

    @GetMapping
    @CheckSecurity(roles = {"ROLE_ADMIN"})
    public ResponseEntity<List<UserDto>> getAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    @PutMapping("/{id}/block")
    @CheckSecurity(roles = {"ROLE_ADMIN"})
    public ResponseEntity<UserDto> block(@PathVariable Long id) {
        return ResponseEntity.ok(userService.setBlocked(id, true));
    }

    @PutMapping("/{id}/unblock")
    @CheckSecurity(roles = {"ROLE_ADMIN"})
    public ResponseEntity<UserDto> unblock(@PathVariable Long id) {
        return ResponseEntity.ok(userService.setBlocked(id, false));
    }

    private Long userId(String authorization) {
        return Long.valueOf(tokenService.parseToken(authorization.substring(7)).getSubject());
    }
}