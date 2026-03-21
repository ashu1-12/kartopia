package com.ecommerce.flipkartclone.mapper;

import com.ecommerce.flipkartclone.dto.RegisterRequest;
import com.ecommerce.flipkartclone.dto.UpdateUserRequest;
import com.ecommerce.flipkartclone.dto.UserResponse;
import com.ecommerce.flipkartclone.entity.User;

public class UserMapper {
    public static User toEntity(RegisterRequest request){
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setMobile(request.getMobile("8769652367"));
        user.setPassword(request.getPassword());

        return user;
    }

    public static void updateEntity(User user, UpdateUserRequest request){
        user.setName(request.getName());
        user.setMobile(request.getMobile());
    }

    public static UserResponse toResponse(User user){
        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setMobile(user.getMobile());
        return dto;
    }
}
