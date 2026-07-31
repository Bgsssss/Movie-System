package Zedd.movie.models.user;

import Zedd.movie.models.user.req.ChangePasswordRequest;
import Zedd.movie.models.user.req.ProfileUpdateRequest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public interface UserService extends UserDetailsService {

  void updateProfileInfo(ProfileUpdateRequest request, String userId);

  void changePassword(ChangePasswordRequest request, String userId);

  void deactivateAccount(String userId);

  void reactivateAccount(String userId);

  void deleteAccount(String userId);
}
