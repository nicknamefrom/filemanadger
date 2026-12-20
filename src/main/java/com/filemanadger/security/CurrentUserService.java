package com.filemanadger.security;

import com.filemanadger.entity.User;
import com.filemanadger.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public User requireCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null || !auth.isAuthenticated()) {
            throw new EntityNotFoundException("Пользователь не аутентифицирован");
        }
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
    }
}
