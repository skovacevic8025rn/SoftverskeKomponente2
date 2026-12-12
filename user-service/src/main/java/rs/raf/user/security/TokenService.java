package rs.raf.user.security;

import io.jsonwebtoken.Claims;

public interface TokenService {

    String generate(Long userId, String username, String role);

    /** Vraca claims ili null ako je token los ili istekao. */
    Claims parseToken(String jwt);
}
