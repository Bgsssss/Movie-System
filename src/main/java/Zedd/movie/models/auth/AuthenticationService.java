package Zedd.movie.models.auth;

import com.zedd.app.auth.request.AuthenticationRequest;
import com.zedd.app.auth.request.RefreshRequest;
import com.zedd.app.auth.request.RegistrationRequest;
import com.zedd.app.auth.response.AuthenticationResponse;

public interface AuthenticationService {

    AuthenticationResponse login(AuthenticationRequest request);

    void register(RegistrationRequest request);

    AuthenticationResponse refreshToken(RefreshRequest req);
}
