package Zedd.movie.models.user;

import Zedd.movie.models.user.req.ChangePasswordRequest;
import Zedd.movie.models.user.req.ProfileUpdateRequest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public interface UserService extends UserDetailsService {

  void updateProfileInfo(ProfileUpdateRequest request, Long userId);

  void changePassword(ChangePasswordRequest request, Long userId);

  void deactivateAccount(Long userId);

  void reactivateAccount(Long userId);

  void deleteAccount(Long userId);
}
