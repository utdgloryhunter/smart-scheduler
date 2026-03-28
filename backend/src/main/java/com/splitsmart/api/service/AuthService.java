package com.splitsmart.api.service;

import com.splitsmart.api.config.JwtService;
import com.splitsmart.api.dto.auth.AuthResponse;
import com.splitsmart.api.dto.auth.LoginRequest;
import com.splitsmart.api.dto.auth.RegisterRequest;
import com.splitsmart.api.dto.user.UserSummaryResponse;
import com.splitsmart.api.entity.AppUser;
import com.splitsmart.api.exception.BadRequestException;
import com.splitsmart.api.repository.AppUserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class AuthService {

    private static final List<String> AVATAR_COLORS = List.of("#1F8A70", "#EE6C4D", "#4F46E5", "#0F766E", "#F59E0B", "#D9485F");

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AppUserRepository appUserRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        appUserRepository.findByEmailIgnoreCase(request.email()).ifPresent(existing -> {
            throw new BadRequestException("An account with this email already exists");
        });

        AppUser user = new AppUser();
        user.setFullName(request.fullName().trim());
        user.setEmail(request.email().trim().toLowerCase(Locale.ROOT));
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setCurrencyPreference(request.currencyPreference().trim().toUpperCase(Locale.ROOT));
        user.setTimezone(request.timezone().trim());
        user.setAvatarColor(pickAvatarColor(user.getEmail()));
        appUserRepository.save(user);
        return createAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(Locale.ROOT), request.password())
        );

        AppUser user = appUserRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));
        return createAuthResponse(user);
    }

    private AuthResponse createAuthResponse(AppUser user) {
        UserDetails principal = User.withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities(List.of())
                .build();
        String token = jwtService.generateToken(principal, Map.of("userId", user.getId(), "name", user.getFullName()));
        return new AuthResponse(token, new UserSummaryResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getAvatarColor(),
                user.getCurrencyPreference()
        ));
    }

    private String pickAvatarColor(String seed) {
        int index = Math.abs(seed.hashCode()) % AVATAR_COLORS.size();
        return AVATAR_COLORS.get(index);
    }
}
