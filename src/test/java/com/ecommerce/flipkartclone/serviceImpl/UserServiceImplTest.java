package com.ecommerce.flipkartclone.serviceImpl;

import com.ecommerce.flipkartclone.dto.RegisterRequest;
import com.ecommerce.flipkartclone.dto.UpdateUserRequest;
import com.ecommerce.flipkartclone.dto.UserResponse;
import com.ecommerce.flipkartclone.entity.User;
import com.ecommerce.flipkartclone.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static com.ecommerce.flipkartclone.mapper.UserMapper.toEntity;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

public class UserServiceImplTest {

    private UserRepository userRepository;
    private UserServiceImpl userService;

    @BeforeEach
    void setUp(){
        userRepository = mock(UserRepository.class);
        userService = new UserServiceImpl(userRepository);
    }

    @Test
    void registerUser_shoulCreateUser_whenEmailNotExists(){
        RegisterRequest request =  new RegisterRequest();
        request.setName("Suyash");
        request.setEmail("suyash@test.com");
        request.setMobile("8769652367");
        request.setPassword("test123");

        given(userRepository.existsByEmail("suyash@test.com")).willReturn(false);

        User savedUser = toEntity(request);
        savedUser.setId(1L);

        given(userRepository.save(any(User.class))).willReturn(savedUser);

        UserResponse response = userService.registerUser(request);

        assertEquals(response.getId(),savedUser.getId(),"User Id should be match");
        assertEquals(response.getEmail(),request.getEmail(),"User's email should be match");

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        assertEquals(userCaptor.getValue().getEmail(),request.getEmail(),"Email of user is matching");
    }
    @Test
    void registerUser_shouldThrowException_whenEmailAlreadyExists(){
        RegisterRequest request =  new RegisterRequest();
        request.setName("Suyash");
        request.setEmail("suyash@test.com");
        request.setMobile("8769652367");
        request.setPassword("test123");

        given(userRepository.existsByEmail("suyash@test.com")).willReturn(true);

        assertThrows(IllegalArgumentException.class,
                ()-> userService.registerUser(request));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void getUserById_shouldReturnUser_ifExists(){
        User user = new User();
        user.setId(1L);
        user.setMobile("9876453426");
        user.setName("Suyash Bhosale");
        user.setEmail("suyash@test.com");

        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        UserResponse userResponse = userService.getUserById(1L);

        assertEquals(user.getId(),userResponse.getId(), "Users' id should match");
        assertEquals(user.getName(),userResponse.getName(),"Users' name should match");
        assertEquals(user.getEmail(),userResponse.getEmail(),"Users' mail should match");

    }

    @Test
    void getUserById_shouldThrowException_ifNotFound(){
        given(userRepository.findById(1L)).willReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                ()-> userService.getUserById(1L));

        verify(userRepository).findById(1L);
    }

    @Test
    void getAllUsers_shouldReturnListOfUsers(){
        User u1 = new User();
        u1.setId(1L);
        u1.setMobile("9876453426");
        u1.setName("Suyash Bhosale");
        u1.setEmail("suyash@test.com");

        User u2 = new User();
        u2.setId(2L);
        u2.setMobile("9834785634");
        u2.setName("Rushikesh");
        u2.setEmail("rushi@test.com");

        given(userRepository.findAll()).willReturn(Arrays.asList(u1, u2));

        List<UserResponse> users = userService.getAllUsers();

        assertEquals(2,users.size(),"Size should match");
        assertEquals("suyash@test.com", users.getFirst().getEmail(),"Users' mail should match");

        verify(userRepository).findAll();
    }

    @Test
    void updateUser_shouldUpdateFields_whenUserExists(){
        Long id = 1L;

        User existing = new User();
        existing.setId(id);
        existing.setName("Old Name");
        existing.setEmail("name@test.com");
        existing.setMobile("8765903456");

        UpdateUserRequest request = new UpdateUserRequest();
        request.setName("New Name");
        request.setMobile("7734569023");

        given(userRepository.findById(id)).willReturn(Optional.of(existing));

        User saved = new User();
        saved.setId(id);
        saved.setName("New Name");
        saved.setEmail("name@test.com");
        saved.setMobile("7734569023");

        given(userRepository.save(existing)).willReturn(saved);

        UserResponse userResponse = userService.updateUser(id, request);

        assertThat(userResponse.getName()).isEqualTo("New Name");
        assertThat(userResponse.getMobile()).isEqualTo("7734569023");

        verify(userRepository).findById(id);
        verify(userRepository).save(existing);

    }
    @Test
    void updateUser_shouldThrowException_whenUserNotFound(){
        Long id = 1L;
        UpdateUserRequest request = new UpdateUserRequest();
        request.setName("New Name");
        request.setMobile("8934526705");

        given(userRepository.findById(id)).willReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> userService.updateUser(id, request));

        verify(userRepository).findById(id);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void deleteUser_shouldDelete_whenUserExists(){
        Long id = 1L;

        given(userRepository.existsById(id)).willReturn(true);

        userService.deleteUser(id);

        verify(userRepository).existsById(id);
        verify(userRepository).deleteById(id);
    }

    @Test
    void deleteUser_shouldThrowException_whenUserNotFound(){
        Long id = 1L;

        given(userRepository.existsById(id)).willReturn(false);

        assertThrows(IllegalArgumentException.class,
                ()-> userService.deleteUser(id));

        verify(userRepository).existsById(id);
        verify(userRepository, never()).deleteById(anyLong());
    }
}
