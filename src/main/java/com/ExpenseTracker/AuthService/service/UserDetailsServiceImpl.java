package com.ExpenseTracker.AuthService.service;

import com.ExpenseTracker.AuthService.entities.UserInfo;
import com.ExpenseTracker.AuthService.eventProducer.UserInfoProducer;
import com.ExpenseTracker.AuthService.model.UserInfoDto;
import com.ExpenseTracker.AuthService.repository.UserRepository;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Objects;
import java.util.UUID;

@Component
@Data
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired private UserRepository userRepository;

    @Autowired private PasswordEncoder passwordEncoder;

    @Autowired private UserInfoProducer userInfoProducer;

    public UserDetailsServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserInfo user = userRepository.findByUsername(username);
        return new CustomUserDetails(user);
    }


    public UserInfo checkIfUserExists(UserInfoDto userInfo){
        return userRepository.findByUsername(userInfo.getUserName());
    }

    public Boolean signUpUser(UserInfoDto userInfo){
        userInfo.setPassword(passwordEncoder.encode(userInfo.getPassword()));

        if (Objects.nonNull(checkIfUserExists(userInfo))){
            return false;
        }
        String userId= UUID.randomUUID().toString();
        UserInfo user = UserInfo.builder()
                .userId(userId)
                .username(userInfo.getUserName())
                .password(userInfo.getPassword())
                .roles(new HashSet<>())
                .build();

        userRepository.save(user);
        userInfoProducer.sendEventToKafka(userInfo);

        return true;
    }
}
