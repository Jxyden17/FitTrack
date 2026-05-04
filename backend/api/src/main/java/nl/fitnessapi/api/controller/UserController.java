package nl.fitnessapi.api.controller;

import nl.fitnessapi.api.dto.UserResponse;
import nl.fitnessapi.api.security.AuthenticatedUser;
import nl.fitnessapi.api.service.interfaces.IAuthService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {
    private final IAuthService authService;

    public UserController(IAuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/me")
    public UserResponse getCurrentUser(Authentication authentication) {
        AuthenticatedUser authenticatedUser = (AuthenticatedUser) authentication.getPrincipal();
        return authService.getCurrentUser(authenticatedUser.userId());
    }
}


