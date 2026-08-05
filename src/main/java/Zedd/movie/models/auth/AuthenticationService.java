package Zedd.movie.models.auth;


import Zedd.movie.enums.Role;
import Zedd.movie.models.auth.req.AuthenticationRequest;
import Zedd.movie.models.auth.req.RefreshRequest;
import Zedd.movie.models.auth.req.RegistrationRequest;
import Zedd.movie.models.auth.res.AuthenticationResponse;

public interface AuthenticationService {

    AuthenticationResponse login(AuthenticationRequest request);

    void register(RegistrationRequest request);

    void registerWithRole(RegistrationRequest request, Role role);

    AuthenticationResponse refreshToken(RefreshRequest req);
}
