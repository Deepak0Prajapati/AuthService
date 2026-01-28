package com.ExpenseTracker.AuthService.service;

import com.ExpenseTracker.AuthService.entities.RefreshToken;
import com.ExpenseTracker.AuthService.entities.UserInfo;
import com.ExpenseTracker.AuthService.repository.TokenRepository;
import com.ExpenseTracker.AuthService.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {

    @Autowired private TokenRepository  tokenRepository;

    @Autowired private UserRepository userRepository;

    public RefreshToken createRefreshToken(String username){
        UserInfo user = userRepository.findByUsername(username);
        RefreshToken refreshToken=RefreshToken.builder()
                .userInfo(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(600000))
                .build();
        return tokenRepository.save(refreshToken);
    }

    public RefreshToken verifyExpiration(RefreshToken token){
        if(token.getExpiryDate().compareTo(Instant.now())<0){
            tokenRepository.delete(token);
            throw new RuntimeException(token.getToken()+" Refresh token was expired. Please make a new Login request");
        }
        return token;
    }

    public Optional<RefreshToken> findByToken(String token){
        return tokenRepository.findByToken(token);
    }


}
