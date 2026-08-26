package Zedd.movie.models.auth.impl;

import Zedd.movie.enums.Role;
import Zedd.movie.exception.BusinessException;
import Zedd.movie.models.auth.AuthenticationService;
import Zedd.movie.models.auth.req.AuthenticationRequest;
import Zedd.movie.models.auth.req.RefreshRequest;
import Zedd.movie.models.auth.req.RegistrationRequest;
import Zedd.movie.models.auth.res.AuthenticationResponse;
import Zedd.movie.models.user.User;
import Zedd.movie.models.user.UserMapper;
import Zedd.movie.models.user.UserRepository;
import Zedd.movie.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import static Zedd.movie.exception.ErrorCode.*;


@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {

  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;
  private final UserRepository userRepository;
  private final UserMapper userMapper;


  @Override
  public AuthenticationResponse login(AuthenticationRequest request) {
    final Authentication auth = this.authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            request.getEmail(),
            request.getPassword()
        )
    );
    final User user = (User) auth.getPrincipal();
    final String token = this.jwtService.generateAccessToken(user.getUsername());
    final String refreshToken = this.jwtService.generateRefreshToken(user.getUsername());
    final String tokenType = "Bearer";
    return AuthenticationResponse.builder()
        .accessToken(token)
        .refreshToken(refreshToken)
        .tokenType(tokenType)
        .build();
  }

  @Override
  @Transactional
  public void register(RegistrationRequest request) {
    checkUserEmail(request.getEmail());
    checkUserPhoneNumber(request.getPhoneNumber());
    checkPasswords(request.getPassword(), request.getConfirmPassword());

    User user = userMapper.toUser(request);
    userRepository.save(user);
  }

  @Override
  @Transactional
  public void registerWithRole(RegistrationRequest request, Role role) {
    User user = validateAndBuildUser(request);
    user.setRole(role);
    userRepository.save(user);
  }

  @Override
  public AuthenticationResponse refreshToken(RefreshRequest req) {
    final String newAccessToken = this.jwtService.refreshAccessToken(req.getRefreshToken());
    final String tokenType = "Bearer";
    return AuthenticationResponse.builder()
        .accessToken(newAccessToken)
        .refreshToken(req.getRefreshToken())
        .tokenType(tokenType)
        .build();
  }

  private User validateAndBuildUser(RegistrationRequest request) {
    checkUserEmail(request.getEmail());
    checkUserPhoneNumber(request.getPhoneNumber());
    checkPasswords(request.getPassword(), request.getConfirmPassword());
    return userMapper.toUser(request);
  }


  private void checkUserEmail(final String email) {
    final boolean emailExists = this.userRepository.existsByEmailIgnoreCase(email);
    if (emailExists) {
      throw new BusinessException(EMAIL_ALREADY_EXISTS);
    }
  }

  private void checkPasswords(final String password,
                              final String confirmPassword) {
    if (password == null || !password.equals(confirmPassword)) {
      throw new BusinessException(PASSWORD_MISMATCH);
    }
  }

  private void checkUserPhoneNumber(final String phoneNumber) {
    final boolean phoneNumberExists = this.userRepository.existsByPhoneNumber(phoneNumber);
    if (phoneNumberExists) {
      throw new BusinessException(PHONE_ALREADY_EXISTS);
    }
  }
}
