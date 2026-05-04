package nl.fitnessapi.api.repository.interfaces;

import nl.fitnessapi.api.model.User;

import java.util.Optional;

public interface IAuthRepository {
    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    User save(User user);
}


