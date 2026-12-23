package rs.raf.user.security;

import io.jsonwebtoken.Claims;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import rs.raf.user.domain.User;
import rs.raf.user.exception.ApiException;
import rs.raf.user.repository.UserRepository;

import java.util.Arrays;

@Aspect
@Component
public class SecurityAspect {

    private final TokenService tokenService;
    private final UserRepository userRepository;

    public SecurityAspect(TokenService tokenService, UserRepository userRepository) {
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }

    @Around("@annotation(checkSecurity)")
    public Object around(ProceedingJoinPoint joinPoint, CheckSecurity checkSecurity) throws Throwable {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        String header = attributes.getRequest().getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Nedostaje token.");
        }
        Claims claims = tokenService.parseToken(header.substring(7));
        if (claims == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Token nije ispravan ili je istekao.");
        }

        User user = userRepository.findById(Long.valueOf(claims.getSubject()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Korisnik ne postoji."));
        if (user.isBlocked()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Nalog je blokiran.");
        }

        String[] roles = checkSecurity.roles();
        if (roles.length > 0 && !Arrays.asList(roles).contains(claims.get("role", String.class))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Nemate pravo pristupa.");
        }
        return joinPoint.proceed();
    }
}