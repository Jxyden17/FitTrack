package nl.fitnessapi.api.service.interfaces;

import nl.fitnessapi.api.dto.UserResponse;
import nl.fitnessapi.api.dto.auth.request.LoginRequest;
import nl.fitnessapi.api.dto.auth.request.RegisterRequest;
import nl.fitnessapi.api.service.result.LoginResult;
import nl.fitnessapi.api.service.result.RefreshResult;

public interface IAuthService {
    UserResponse register(RegisterRequest request);

    LoginResult login(LoginRequest request);

    RefreshResult refresh(String refreshToken);

    void logout(String refreshToken);

    UserResponse getCurrentUser(Long userId);
}


