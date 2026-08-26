package Zedd.movie.models.auth;



import Zedd.movie.models.auth.req.AdminRegistrationRequest;
import Zedd.movie.models.auth.req.AuthenticationRequest;
import Zedd.movie.models.auth.req.RefreshRequest;
import Zedd.movie.models.auth.req.RegistrationRequest;
import Zedd.movie.models.auth.res.AuthenticationResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication API")
public class AuthenticationController {

    private final AuthenticationService service;

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(
            @Valid
            @RequestBody
            final AuthenticationRequest request) {
        return ResponseEntity.ok(this.service.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(
            @Valid
            @RequestBody
            final RegistrationRequest request) {
        this.service.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .build();
    }

  /**
   * Admin-only: creates an ADMIN or SUPER_ADMIN account. Only an existing
   * SUPER_ADMIN can call this — never reachable from public registration.
   * The very first SUPER_ADMIN account still needs to be created some
   * other way (e.g. a bootstrap seed on startup, or directly in the DB),
   * since nobody with that role exists yet to call this endpoint.
   */
  @PostMapping("/register-admin")
  @PreAuthorize("hasRole('SUPER_ADMIN')")
  public ResponseEntity<Void> registerAdmin(
      @Valid
      @RequestBody
      final AdminRegistrationRequest request) {
    this.service.registerWithRole(request.getRegistrationRequest(), request.getRole());
    return ResponseEntity.status(HttpStatus.CREATED)
        .build();
  }


  @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponse> refresh(
            @RequestBody
            final RefreshRequest request) {
        return ResponseEntity.ok(this.service.refreshToken(request));
    }
}
