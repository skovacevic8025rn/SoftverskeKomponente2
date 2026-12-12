package rs.raf.user.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.raf.user.domain.Role;
import rs.raf.user.domain.User;
import rs.raf.user.dto.*;
import rs.raf.user.exception.ApiException;
import rs.raf.user.repository.RoleRepository;
import rs.raf.user.repository.UserRepository;
import rs.raf.user.security.TokenService;
import rs.raf.user.service.UserService;

import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final String DEFAULT_ROLE = "ROLE_USER";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Override
    public UserDto register(UserCreateDto dto) {
        if (userRepository.existsByUsername(dto.username())) {
            throw new ApiException(HttpStatus.CONFLICT, "Korisnicko ime je zauzeto.");
        }
        if (userRepository.existsByEmail(dto.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email je vec registrovan.");
        }
        Role role = roleRepository.findByName(DEFAULT_ROLE)
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Uloga nije podesena."));

        User user = new User();
        user.setUsername(dto.username());
        user.setEmail(dto.email());
        user.setFirstName(dto.firstName());
        user.setLastName(dto.lastName());
        user.setPassword(passwordEncoder.encode(dto.password()));
        user.setRole(role);
        return toDto(userRepository.save(user));
    }

    @Override
    public LoginResponseDto login(LoginRequestDto dto) {
        // ista poruka za pogresno ime i pogresnu lozinku, da se ne otkriva koji korisnici postoje
        User user = userRepository.findByUsername(dto.username())
                .filter(u -> passwordEncoder.matches(dto.password(), u.getPassword()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Pogresno korisnicko ime ili lozinka."));

        return new LoginResponseDto(
                tokenService.generate(user.getId(), user.getUsername(), user.getRole().getName()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> findAll() {
        return userRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto findById(Long id) {
        return userRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Korisnik sa id " + id + " ne postoji."));
    }

    private UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getUsername(), u.getEmail(),
                u.getFirstName(), u.getLastName(), u.getRole().getName());
    }
}
