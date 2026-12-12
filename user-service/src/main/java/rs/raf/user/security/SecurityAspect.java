package rs.raf.user.security;

import io.jsonwebtoken.Claims;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import rs.raf.user.exception.ApiException;

import java.util.Arrays;

@Aspect
@Component
public class SecurityAspect {

    private final TokenService tokenService;

    public SecurityAspect(TokenService tokenService) {
        this.tokenService = tokenService;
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

        String[] roles = checkSecurity.roles();
        String role = claims.get("role", String.class);
        if (roles.length > 0 && !Arrays.asList(roles).contains(role)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Nemate pravo pristupa.");
        }
        return joinPoint.proceed();
    }
}
