package com.ExpenseTracker.AuthService.model;

import com.ExpenseTracker.AuthService.entities.UserInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import tools.jackson.databind.PropertyNamingStrategy;
import tools.jackson.databind.annotation.JsonNaming;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class UserInfoDto extends UserInfo {
    @JsonProperty("user_name")
    private String userName;
    @JsonProperty("first_name")
    private String lastName;
    @JsonProperty("last_name")
    private Long mobileNumber;
    @JsonProperty("mobile_number")
    private String email;
}
