package com.kartik.EcomApplication.auth.dto;

import lombok.Data;

import java.util.List;

@Data
public class LoginUserResponse {
    String id;
    String email;
    String role;
    String accessToken;
    String refreshToken;
}
