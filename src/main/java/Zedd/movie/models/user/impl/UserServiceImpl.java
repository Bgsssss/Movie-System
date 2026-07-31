package Zedd.movie.models.user.impl;

import Zedd.movie.exception.BusinessException;
import Zedd.movie.models.user.User;
import Zedd.movie.models.user.UserMapper;
import Zedd.movie.models.user.UserRepository;
import Zedd.movie.models.user.UserService;
import Zedd.movie.models.user.req.ChangePasswordRequest;
import Zedd.movie.models.user.req.ProfileUpdateRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import static Zedd.movie.exception.ErrorCode.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final UserMapper userMapper;

  @Override
  public void updateProfileInfo(ProfileUpdateRequest request, String userId) {
    final User savedUser = this.userRepository.findById(userId)
        .orElseThrow(() -> new BusinessException(USER_NOT_FOUND, userId));

    this.userMapper.mergeUserInfo(savedUser, request);
    this.userRepository.save(savedUser);
  }

  @Override
  public void changePassword(ChangePasswordRequest request, String userId) {
    if (!request.getNewPassword().equals(request.getConfirmNewPassword())){
      throw new BusinessException(CHANGE_PASSWORD_MISMATCH);
    }

    final User savedUser = this.userRepository.findById(userId)
        .orElseThrow(() -> new BusinessException(USER_NOT_FOUND, userId));

    if (!this.passwordEncoder.matches(request.getCurrentPassword(),
        savedUser.getPassword())){
      throw new BusinessException(INVALID_CURRENT_PASSWORD);
    }

    final String encoded = this.passwordEncoder.encode(request.getNewPassword());
    savedUser.setPassword(encoded);
    this.userRepository.save(savedUser);
  }

  @Override
  public void deactivateAccount(String userId) {
    final User user = this.userRepository.findById(userId)
        .orElseThrow(() -> new BusinessException(USER_NOT_FOUND));

    if (!user.isEnabled()){
      throw new BusinessException(ACCOUNT_ALREADY_DEACTIVATED);
    }

    user.setEnabled(false);
    this.userRepository.save(user);
  }

  @Override
  public void reactivateAccount(String userId) {
    final User user = this.userRepository.findById(userId)
        .orElseThrow(() -> new BusinessException(USER_NOT_FOUND));

    if (user.isEnabled()){
      throw new BusinessException(ACCOUNT_ALREADY_ACTIVE);
    }

    user.setEnabled(true);
    this.userRepository.save(user);
  }

  @Override
  public void deleteAccount(String userId) {

  }

  @Override
  public UserDetails loadUserByUsername(final String userEmail) throws UsernameNotFoundException {
    return this.userRepository.findByEmailIgnoreCase(userEmail)
        .orElseThrow(() -> new UsernameNotFoundException("User not found with userEmail : " + userEmail));
  }
}
