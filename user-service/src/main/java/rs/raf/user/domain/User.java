package rs.raf.user.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

// "users" jer je USER rezervisana rec u H2 bazi
@Setter
@Getter
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    private String firstName;
    private String lastName;

    // BCrypt hes, nikad originalna lozinka
    @Column(nullable = false)
    private String password;

    @ManyToOne(optional = false)
    private Role role;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private boolean blocked;
}