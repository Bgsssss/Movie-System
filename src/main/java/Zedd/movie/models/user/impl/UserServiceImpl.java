package Zedd.movie.models.user.impl;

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

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final UserMapper userMapper;

  @Override
  public void updateProfileInfo(ProfileUpdateRequest request, String userId) {

  }

  @Override
  public void changePassword(ChangePasswordRequest request, String userId) {

  }

  @Override
  public void deactivateAccount(String userId) {

  }

  @Override
  public void reactivateAccount(String userId) {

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
