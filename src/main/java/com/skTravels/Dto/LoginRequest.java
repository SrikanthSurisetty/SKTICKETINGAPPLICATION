package com.skTravels.Dto;

import lombok.Data;

@Data
public class LoginRequest {

    private String username; // email OR phoneNumber
    private String password;
}
