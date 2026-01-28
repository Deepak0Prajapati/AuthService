package com.ExpenseTracker.AuthService.controller;

import com.ExpenseTracker.AuthService.entities.RefreshToken;
import com.ExpenseTracker.AuthService.model.UserInfoDto;
import com.ExpenseTracker.AuthService.response.JwtResponseDto;
import com.ExpenseTracker.AuthService.service.JwtService;
import com.ExpenseTracker.AuthService.service.RefreshTokenService;
import com.ExpenseTracker.AuthService.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    @Autowired private JwtService jwtService;
    @Autowired private RefreshTokenService refreshTokenService;
    @Autowired private UserDetailsServiceImpl userDetailsService;

    @PostMapping("/auth/v1/signup")
    public ResponseEntity Signup(@RequestBody UserInfoDto userInfoDto){
        try{
            Boolean isSignedUpUser = userDetailsService.signUpUser(userInfoDto);
            if(Boolean.FALSE.equals(isSignedUpUser)){
                return new ResponseEntity<>("Username already exists", HttpStatus.BAD_REQUEST);
            }
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(userInfoDto.getUserName());
            String accessToken = jwtService.generateToken(userInfoDto.getUserName());
            return new ResponseEntity<>(JwtResponseDto.builder().accessToken(accessToken).token(refreshToken.getToken()).build(),HttpStatus.CREATED);

        } catch (Exception e) {
            return new ResponseEntity<>("Exception in user service",HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }




}
