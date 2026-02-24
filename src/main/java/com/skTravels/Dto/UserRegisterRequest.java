package com.skTravels.Dto;

import com.skTravels.enums.Gender;
import com.skTravels.enums.Role;

import lombok.Data;

@Data
public class UserRegisterRequest {

    private String name;
    private String email;       // optional
    private String phoneNumber; // mandatory
    private String password;
	public Gender  gender;
	private Role role;
}

