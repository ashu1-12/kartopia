package com.ecommerce.flipkartclone.service;

import com.ecommerce.flipkartclone.dto.AuthRequest;
import com.ecommerce.flipkartclone.dto.AuthResponse;
import com.ecommerce.flipkartclone.dto.RegisterRequest;
import com.ecommerce.flipkartclone.dto.UserResponse;
import jakarta.validation.Valid;

public interface AuthService {

    /*register user */
    UserResponse register(@Valid RegisterRequest request);

    /* login user */
    AuthResponse login(@Valid AuthRequest request);
}
