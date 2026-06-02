package com.kartik.EcomApplication.auth.services;

import com.kartik.EcomApplication.auth.dto.APIResponse;
import com.kartik.EcomApplication.auth.dto.LoginUserResponse;
import com.kartik.EcomApplication.auth.dto.RegisterUserResponse;
import com.kartik.EcomApplication.auth.model.RefreshToken;
import com.kartik.EcomApplication.auth.model.Role;
import com.kartik.EcomApplication.auth.model.User;
import com.kartik.EcomApplication.auth.repository.RefreshTokenRepository;
import com.kartik.EcomApplication.auth.repository.UserRepository;
import com.kartik.EcomApplication.util.JWTUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTUtil jwtUtil;

    @Value("${jwt.refresh_expiration}")
    private long REFRESH_EXPIRATION_TIME;

    public APIResponse<RegisterUserResponse> registerUser(String email, String password){
        if(userRepository.findByEmail(email).isPresent()){
            return new APIResponse<>(false, "User already exists.", null);
        }
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(Role.USER);
        User savedUser = userRepository.save(user);
        return APIResponse.success("User created successfully.", mapToRegisterUserResponse(savedUser));
    }

    public APIResponse<LoginUserResponse> loginUser(String email, String password){
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    email,
                    password
            ));

            User user = userRepository.findByEmail(email)
                    .orElseThrow();

            String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail(), List.of(user.getRole().name()));
            String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        RefreshToken token = new RefreshToken(user, refreshToken, LocalDateTime.now().plusSeconds(REFRESH_EXPIRATION_TIME / 1000));
        refreshTokenRepository.save(token);

            LoginUserResponse response = new LoginUserResponse();
            response.setId(user.getId().toString());
            response.setEmail(user.getEmail());
            response.setRole(user.getRole().name());
            response.setAccessToken(accessToken);
            response.setRefreshToken(refreshToken);

            return APIResponse.success("Login successful.", response);
    }

    private RegisterUserResponse mapToRegisterUserResponse(User savedUser) {
        RegisterUserResponse response = new RegisterUserResponse();
        response.setId(savedUser.getId().toString());
        response.setEmail(savedUser.getEmail());
        response.setRole(savedUser.getRole().name());
        return response;
    }
}
