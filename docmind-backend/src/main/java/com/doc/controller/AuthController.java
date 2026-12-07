package com.doc.controller;

import com.doc.dto.LoginRequest;
import com.doc.dto.LoginResponse;
import com.doc.dto.RegisterUserRequest;
import com.doc.dto.UserDto;
import com.doc.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    //login api
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request
    ){
       return null;
    }

    //register api
    @PostMapping("/register")
    public ResponseEntity<UserDto> register(
           @Valid @RequestBody RegisterUserRequest userRequest
    ){
        UserDto userDto =  userService.registerUser(userRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(userDto);
    }

}