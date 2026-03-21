package com.ecommerce.flipkartclone.service;

import com.ecommerce.flipkartclone.dto.RegisterRequest;
import com.ecommerce.flipkartclone.dto.UpdateUserRequest;
import com.ecommerce.flipkartclone.dto.UserResponse;
import com.ecommerce.flipkartclone.entity.User;

import java.util.List;

public interface UserService {

    /*register user */
    UserResponse registerUser(RegisterRequest request);

    /* get user using id */
    UserResponse getUserById(Long id);

    /*enlist all users */
    List<UserResponse> getAllUsers();

    /* update users' name and mobile */
    UserResponse updateUser(Long id, UpdateUserRequest request);

    //delete user using id
    void deleteUser(Long id);
}
