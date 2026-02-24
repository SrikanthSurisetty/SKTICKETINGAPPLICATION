package com.skTravels.servicesImpl;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.skTravels.entity.Users;
import com.skTravels.repository.UsersRepository;
import com.skTravels.security.CustomUserDetails;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UsersRepository usersRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        // login using email OR phone number
        Users user = usersRepository.findByEmail(username)
                .orElseGet(() ->
                        usersRepository.findByPhoneNumber(username)
                                .orElseThrow(() ->
                                        new UsernameNotFoundException("User not found"))
                );

        return new CustomUserDetails(user);
    }
}



