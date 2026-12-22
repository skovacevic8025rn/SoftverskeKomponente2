package rs.raf.user.dto;

// Namerno nema password polja
public record UserDto(Long id, String username, String email, String firstName,
                      String lastName, String role, boolean blocked) {
}