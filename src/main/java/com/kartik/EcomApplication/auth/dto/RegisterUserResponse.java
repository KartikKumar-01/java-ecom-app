package com.kartik.EcomApplication.auth.dto;

import lombok.Data;


@Data
public class RegisterUserResponse {
    String id;
    String email;
    String role;
}
