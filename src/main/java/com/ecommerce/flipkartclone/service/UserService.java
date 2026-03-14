package com.ecommerce.flipkartclone.service;

import com.ecommerce.flipkartclone.dto.RegisterRequest;
import com.ecommerce.flipkartclone.dto.UserResponse;

public interface UserService {

    UserResponse registerUser(RegisterRequest request);
}
