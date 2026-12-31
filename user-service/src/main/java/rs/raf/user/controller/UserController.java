package rs.raf.user.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.raf.user.dto.UserDto;
import rs.raf.user.dto.UserUpdateDto;
import rs.raf.user.security.CheckSecurity;
import rs.raf.user.security.TokenService;
import rs.raf.user.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final TokenService tokenService;

    public UserController(UserService userService, TokenService tokenService) {
        this.userService = userService;
        this.tokenService = tokenService;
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