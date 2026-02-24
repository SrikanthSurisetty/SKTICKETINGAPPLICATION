package com.skTravels.service;

import java.util.List;

import com.skTravels.Dto.UserRegisterRequest;
import com.skTravels.entity.Users;

public interface UsersService {

    Users registerUser(UserRegisterRequest request);

    List<Users> getAllUsers();

    void deleteUser(Long id);

    Users updateUser(Long id, UserRegisterRequest request);

	Users createAdmin(UserRegisterRequest request);
}

