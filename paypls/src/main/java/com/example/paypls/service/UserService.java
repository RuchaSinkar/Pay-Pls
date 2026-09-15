package com.example.paypls.service;

import com.example.paypls.dto.request.CreateUserDto;
import com.example.paypls.dto.response.UserResponseDto;
import com.example.paypls.entity.User;
import com.example.paypls.exception.DuplicateResourceException;
import com.example.paypls.exception.ResourceNotFoundException;
import com.example.paypls.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    public UserResponseDto createUser(CreateUserDto dto) throws DuplicateResourceException {
        Optional<User> existingUser = userRepository.findByPhoneNumber(dto.getPhoneNumber());
        if (existingUser.isPresent()) throw new DuplicateResourceException("User Already Exists with this phone number");
        UserResponseDto userResponseDto = new UserResponseDto();

            User user = new User();
            user.setName(dto.getName());
            user.setPhoneNumber(dto.getPhoneNumber());
            user.setRole(dto.getRole());
        userRepository.save(user);
        userResponseDto.setId(user.getId());
        userResponseDto.setName(user.getName());
            userResponseDto.setPhoneNumber(user.getPhoneNumber());
            userResponseDto.setCreatedAt(user.getCreatedAt());
            userResponseDto.setRole(user.getRole());

        return userResponseDto;
    }

    public UserResponseDto getUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User Not found"));
        UserResponseDto userResponseDto=new UserResponseDto();
        userResponseDto.setId(user.getId());
        userResponseDto.setRole(user.getRole());
        userResponseDto.setPhoneNumber(user.getPhoneNumber());
        userResponseDto.setName(user.getName());
        return userResponseDto;
    }


}
