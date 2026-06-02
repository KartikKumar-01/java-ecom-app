package com.kartik.EcomApplication.auth.dto;

import lombok.Data;

@Data
public class APIResponse<T> {
    private boolean success;
    private String message;
    private T data;

    public APIResponse(boolean success, String message, T data){
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static <T> APIResponse<T> success(String message, T data){
        return new APIResponse<>(true, message, data);
    }

    public static <T> APIResponse<T> failure(String message){
        return new APIResponse<>(false, message, null);
    }

}