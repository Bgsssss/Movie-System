package Zedd.movie.models.user;

import Zedd.movie.enums.Role;
import Zedd.movie.models.auth.req.RegistrationRequest;
import Zedd.movie.models.user.req.ProfileUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserMapper {
  private final PasswordEncoder passwordEncoder;

  public User toUser(final RegistrationRequest request) {
    return User.builder()
        .firstName(request.getFirstName())
        .lastName(request.getLastName())
        .email(request.getEmail())
        .phoneNumber(request.getPhoneNumber())
        .password(this.passwordEncoder.encode(request.getPassword()))
        .role(Role.ROLE_USER)
        .enabled(true)
        .locked(false)
        .credentialsExpired(false)
        .emailVerified(false)
        .phoneVerified(false)
        .build();
  }

  public void mergeUserInfo(final User user, final ProfileUpdateRequest request) {
    if (StringUtils.isNotBlank(request.getFirstName()) && !user.getFirstName()
        .equals(request.getFirstName())) {
      user.setFirstName(request.getFirstName());
    }
    if (StringUtils.isNotBlank(request.getLastName()) && !user.getLastName()
        .equals(request.getLastName())) {
      user.setLastName(request.getLastName());
    }
    if (request.getDateOfBirth() != null && !request.getDateOfBirth()
        .equals(user.getDateOfBirth())) {
      user.setDateOfBirth(request.getDateOfBirth());
    }
  }
}
