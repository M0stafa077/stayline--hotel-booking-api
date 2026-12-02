package com.stayline.auth;

import com.stayline.auth.dtos.LoginRequest;
import com.stayline.auth.dtos.RegisterRequest;
import com.stayline.auth.dtos.TokenDto;
import com.stayline.auth.exception.EmailTakenException;
import com.stayline.auth.exception.InvalidCredentialsException;
import com.stayline.user.User;
import com.stayline.user.UserRepository;
import com.stayline.user.dtos.UserDto;
import com.stayline.user.enums.Role;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final String dummyHash;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.dummyHash = passwordEncoder.encode("not-a-real-password");
    }

    @Transactional
    public UserDto register(RegisterRequest request) {
        String email = User.normalizeEmail(request.email());
        if (users.existsByEmail(email)) {
            throw new EmailTakenException();
        }
        try {
            User user = users.saveAndFlush(new User(email, passwordEncoder.encode(request.password()), request.firstName().strip(), request.lastName().strip(), Role.GUEST));
            return UserDto.of(user);
        } catch (DataIntegrityViolationException ex) {
            throw new EmailTakenException();
        }
    }

    @Transactional(readOnly = true)
    public TokenDto login(LoginRequest request) {
        Optional<User> user = users.findByEmail(User.normalizeEmail(request.email()));
        String hash = user.map(User::getPasswordHash).orElse(dummyHash);
        boolean matches = passwordEncoder.matches(request.password(), hash);
        if (user.isEmpty() || !matches) {
            throw new InvalidCredentialsException();
        }
        return tokenService.issue(user.get());
    }
}
