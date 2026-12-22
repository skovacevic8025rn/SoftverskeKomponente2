package rs.raf.user.service;

import rs.raf.user.dto.*;

import java.util.List;

public interface UserService {

    UserDto register(UserCreateDto dto);

    LoginResponseDto login(LoginRequestDto dto);

    List<UserDto> findAll();

    UserDto findById(Long id);

    UserDto update(Long id, UserUpdateDto dto);

    UserDto setBlocked(Long id, boolean blocked);
}