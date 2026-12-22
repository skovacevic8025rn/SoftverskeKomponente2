package rs.raf.user.runner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import rs.raf.user.domain.Role;
import rs.raf.user.domain.User;
import rs.raf.user.repository.RoleRepository;
import rs.raf.user.repository.UserRepository;

/** Pri svakom startu (H2 je u memoriji) ubacuje uloge i admina da imas sa cim da testiras. */
@Component
public class TestDataRunner implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public TestDataRunner(RoleRepository roleRepository, UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        roleRepository.save(new Role("ROLE_USER"));
        Role operatorRole = roleRepository.save(new Role("ROLE_OPERATOR"));
        Role adminRole = roleRepository.save(new Role("ROLE_ADMIN"));

        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@karting.rs");
        admin.setFirstName("Admin");
        admin.setLastName("Admin");
        admin.setPassword(passwordEncoder.encode("admin1234"));
        admin.setRole(adminRole);
        admin.setActive(true);
        userRepository.save(admin);

        User operator = new User();
        operator.setUsername("operator");
        operator.setEmail("operator@karting.rs");
        operator.setFirstName("Operator");
        operator.setLastName("Operator");
        operator.setPassword(passwordEncoder.encode("operator1234"));
        operator.setRole(operatorRole);
        operator.setActive(true);
        userRepository.save(operator);
    }
}
