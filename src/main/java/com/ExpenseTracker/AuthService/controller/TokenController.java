package com.ExpenseTracker.AuthService.controller;

import com.ExpenseTracker.AuthService.entities.RefreshToken;
import com.ExpenseTracker.AuthService.request.AuthRequestDto;
import com.ExpenseTracker.AuthService.request.RefreshTokenRequestDto;
import com.ExpenseTracker.AuthService.response.JwtResponseDto;
import com.ExpenseTracker.AuthService.service.JwtService;
import com.ExpenseTracker.AuthService.service.RefreshTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TokenController {

    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private RefreshTokenService refreshTokenService;
    @Autowired private JwtService jwtService;

    @PostMapping("auth/v1/login")
    public ResponseEntity AuthenticateAndGetToken(@RequestBody AuthRequestDto authRequestDto){
        Authentication authenticate = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequestDto.getUsername(), authRequestDto.getPassword()));
        if(authenticate.isAuthenticated()){
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(authRequestDto.getUsername());
            return new ResponseEntity<>(
                     JwtResponseDto.builder()
                             .accessToken(jwtService.generateToken(authRequestDto.getUsername()))
                             .token(refreshToken.getToken())
                             .build(), HttpStatus.OK
            );
        }else {
            return new ResponseEntity<>("Exception in user service",HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("auth/v1/refreshToken")
    public ResponseEntity refreshToken(@RequestBody RefreshTokenRequestDto refreshTokenRequestDto){
        return refreshTokenService.findByToken(refreshTokenRequestDto.getToken())
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUserInfo)
                .map(userInfo -> {
                    String accessToken = jwtService.generateToken(userInfo.getUsername());
                    return new ResponseEntity<>(
                            JwtResponseDto.builder()
                                    .accessToken(accessToken)
                                    .token(refreshTokenRequestDto.getToken())
                                    .build(), HttpStatus.OK
                    );
                }).orElseThrow(()->new RuntimeException("Refresh token is not in database!"));
    }


}
