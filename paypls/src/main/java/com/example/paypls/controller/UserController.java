package com.example.paypls.controller;

import com.example.paypls.dto.request.CreateUserDto;
import com.example.paypls.dto.response.UserResponseDto;
import com.example.paypls.exception.DuplicateResourceException;
import com.example.paypls.service.EmailService;
import com.example.paypls.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    @PostMapping
    public UserResponseDto createUsers(@Valid @RequestBody CreateUserDto dto) throws DuplicateResourceException {
        return userService.createUser(dto);
    }

    @GetMapping("/{id}")
    public UserResponseDto getUserById(@PathVariable Long id){
        return userService.getUserById(id);
    }

}
