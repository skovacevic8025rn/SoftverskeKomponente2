package rs.raf.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.raf.user.domain.User;
import rs.raf.user.domain.VerificationToken;

import java.time.Instant;
import java.util.Optional;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {

    Optional<VerificationToken> findByTokenHash(String tokenHash);

    // vraca 1 samo ako token postoji, nije iskoriscen i nije istekao
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update VerificationToken t set t.usedAt = :now where t.tokenHash = :hash "
            + "and t.type = :type and t.usedAt is null and t.expiresAt > :now")
    int markUsed(@Param("hash") String hash, @Param("type") VerificationToken.Type type,
                 @Param("now") Instant now);

    @Modifying(flushAutomatically = true)
    @Query("update VerificationToken t set t.usedAt = :now where t.user = :user "
            + "and t.type = :type and t.usedAt is null")
    void invalidate(@Param("user") User user, @Param("type") VerificationToken.Type type,
                    @Param("now") Instant now);
}