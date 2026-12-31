package com.freeuni.coursewhisperer.service;

import com.freeuni.coursewhisperer.data.api.dto.LoginDTO;
import com.freeuni.coursewhisperer.data.api.dto.LoginResponse;
import com.freeuni.coursewhisperer.data.entity.UserEntity;
import com.freeuni.coursewhisperer.exception.ExceptionFactory;
import com.freeuni.coursewhisperer.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public LoginService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public LoginResponse login(LoginDTO login) {
        UserEntity user = userRepository.findByUsername(login.getUsername());
        // The same answer for both cases, so nobody can find out which usernames exist
        if (user == null || !passwordEncoder.matches(login.getPassword(), user.getPassword())) {
            throw ExceptionFactory.wrongCredentials();
        }
        return new LoginResponse(user.getUsername(), tokenService.createToken(user));
    }
}
