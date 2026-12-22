package rs.raf.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserUpdateDto(@NotBlank @Email String email,
                            @NotBlank String firstName,
                            @NotBlank String lastName) {
}