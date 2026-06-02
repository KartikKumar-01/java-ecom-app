package com.kartik.EcomApplication.auth.controllers;

import com.kartik.EcomApplication.auth.dto.APIResponse;
import com.kartik.EcomApplication.auth.dto.AuthUserRequest;
import com.kartik.EcomApplication.auth.dto.LoginUserResponse;
import com.kartik.EcomApplication.auth.dto.RegisterUserResponse;
import com.kartik.EcomApplication.auth.services.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<APIResponse<RegisterUserResponse>> registerUser(
            @Valid @RequestBody AuthUserRequest request
    ){
        APIResponse<RegisterUserResponse> response = userService.registerUser(request.getEmail(), request.getPassword());
        if(response.isSuccess()) return ResponseEntity.status(HttpStatus.CREATED).body(response);
        return ResponseEntity.badRequest().body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<APIResponse<LoginUserResponse>> loginUser(
            @Valid @RequestBody AuthUserRequest request,
            HttpServletResponse response
            ){
        try {
            APIResponse<LoginUserResponse> loginResponse = userService.loginUser(request.getEmail(), request.getPassword());

            ResponseCookie cookie = ResponseCookie.from("refreshToken", loginResponse.getData().getRefreshToken())
                    .httpOnly(true)
                    .secure(false)
                    .sameSite("Strict")
                    .path("/")
                    .maxAge(7 * 24 * 60 * 60)
                    .build();

            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

            loginResponse.getData().setRefreshToken(null);
            return ResponseEntity.status(HttpStatus.OK).body(loginResponse);
        }catch (BadCredentialsException e){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new APIResponse<>(false, "Email or password incorrect.", null));
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new APIResponse<>(false, "Internal Server Error.", null));
        }
    }
}
