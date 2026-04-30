package com.zippy_core_service.auth;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
}