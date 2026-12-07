package com.doc.controller;

import com.doc.dto.LoginRequest;
import com.doc.dto.LoginResponse;
import com.doc.dto.RegisterUserRequest;
import com.doc.dto.UserDto;
import com.doc.entity.User;
import com.doc.service.CustomUserDetail;
import com.doc.service.JwtService;
import com.doc.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    //login api
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request
    ) {
        //authenticate and return the token and user
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                request.username(),
                request.password()
        );

        Authentication authenticated = authenticationManager.authenticate(authentication);

        CustomUserDetail userDetail = (CustomUserDetail)authenticated.getPrincipal();
        User user = userDetail.getUser();

        String token = jwtService.generateToken(userDetail);

        var response = new LoginResponse(token,new UserDto(user.getId(),user.getUserName(),user.getEmail(),user.getRole()));
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    //register api
    @PostMapping("/register")
    public ResponseEntity<UserDto> register(
            @Valid @RequestBody RegisterUserRequest userRequest
    ) {
        UserDto userDto = userService.registerUser(userRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(userDto);
    }

}