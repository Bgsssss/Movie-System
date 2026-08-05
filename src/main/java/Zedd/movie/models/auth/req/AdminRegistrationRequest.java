package Zedd.movie.models.auth.req;

import Zedd.movie.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AdminRegistrationRequest {

  @NotNull(message = "VALIDATION.ADMIN_REGISTRATION.DETAILS.NULL")
  @Valid
  RegistrationRequest registrationRequest;

  @NotNull(message = "VALIDATION.ADMIN_REGISTRATION.ROLE.NULL")
  @Schema(example = "ROLE_ADMIN")
  Role role;
}

