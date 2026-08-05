package Zedd.movie.CommandLineRunner;

import Zedd.movie.config.SuperAdminBootstrapProperties;
import Zedd.movie.enums.Role;
import Zedd.movie.models.user.User;
import Zedd.movie.models.user.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates exactly one SUPER_ADMIN account on application startup, but only
 * if no SUPER_ADMIN exists yet in the database. This solves the
 * chicken-and-egg problem: /register-admin requires a SUPER_ADMIN to call
 * it, but the very first one has to come from somewhere.
 *
 * Safe to leave enabled permanently — after the first run it's a no-op on
 * every subsequent startup, since a SUPER_ADMIN will already exist.
 */
@Component
@Slf4j
public class SuperAdminBootstrapRunner implements CommandLineRunner {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final SuperAdminBootstrapProperties properties;

  public SuperAdminBootstrapRunner(UserRepository userRepository,
                                   PasswordEncoder passwordEncoder,
                                   SuperAdminBootstrapProperties properties) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.properties = properties;
  }

  @Override
  @Transactional
  public void run(String... args) {
    boolean superAdminExists = userRepository.existsByRole(Role.ROLE_SUPER_ADMIN);
    if (superAdminExists) {
      log.info("Super Admin account already exists, skipping bootstrap.");
      return;
    }

    User superAdmin = User.builder()
        .firstName(properties.getFirstName())
        .lastName(properties.getLastName())
        .email(properties.getEmail())
        .phoneNumber(properties.getPhoneNumber())
        .password(passwordEncoder.encode(properties.getPassword()))
        .role(Role.ROLE_SUPER_ADMIN)
        .enabled(true)
        .locked(false)
        .credentialsExpired(false)
        .emailVerified(true)
        .phoneVerified(true)
        .build();

    userRepository.save(superAdmin);
    log.warn("Bootstrapped initial Super Admin account with email: {}. " +
        "Log in and change the password immediately.", properties.getEmail());
  }
}