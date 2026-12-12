package rs.raf.user.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Stavi na metodu kontrolera. Zahteva ispravan JWT u Authorization headeru.
 * Ako su navedene uloge, korisnik mora imati jednu od njih. Prazno = bilo koji ulogovan korisnik.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface CheckSecurity {
    String[] roles() default {};
}
