package com.ecommerce.flipkartclone.serviceImpl;

import com.ecommerce.flipkartclone.dto.RegisterRequest;
import com.ecommerce.flipkartclone.dto.UpdateUserRequest;
import com.ecommerce.flipkartclone.dto.UserResponse;
import com.ecommerce.flipkartclone.entity.User;
import com.ecommerce.flipkartclone.mapper.UserMapper;
import com.ecommerce.flipkartclone.repository.UserRepository;
import com.ecommerce.flipkartclone.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.ecommerce.flipkartclone.mapper.UserMapper.toEntity;
import static com.ecommerce.flipkartclone.mapper.UserMapper.toResponse;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    /* register the user */
    public UserServiceImpl(UserRepository userRepository){
        this.userRepository=userRepository;
    }

    @Transactional
    public UserResponse registerUser(RegisterRequest request) {

        if(userRepository.existsByEmail(request.getEmail())){
           throw new IllegalArgumentException("Email is already registered");
        }

        User user = toEntity(request);
        User savedUser = userRepository.save(user);
        return toResponse(savedUser);
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(()-> new IllegalArgumentException("User not found with id "+id));

        return toResponse(user);

    }

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserMapper::toResponse)
                .toList();
    }

    @Override
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(()-> new IllegalArgumentException("User not found with id "+id));
        user.setName(request.getName());
        user.setMobile(request.getMobile());

        User updatedUser = userRepository.save(user);
        return toResponse(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {
        if(!userRepository.existsById(id)){
            throw new IllegalArgumentException("User not found with id "+ id);
        }
        userRepository.deleteById(id);
    }
}
