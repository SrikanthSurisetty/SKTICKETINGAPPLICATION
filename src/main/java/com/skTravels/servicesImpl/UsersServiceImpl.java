package com.skTravels.servicesImpl;

import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.skTravels.Dto.UserRegisterRequest;
import com.skTravels.entity.Users;
import com.skTravels.enums.Role;
import com.skTravels.enums.UserStatus;
import com.skTravels.repository.UsersRepository;
import com.skTravels.service.UsersService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsersServiceImpl implements UsersService {

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public Users registerUser(UserRegisterRequest request) {
        // Validation Logic
        if (request.getPhoneNumber() == null || request.getPhoneNumber().isEmpty()) {
            throw new RuntimeException("Phone number is required");
        }
        if (usersRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new RuntimeException("Phone number already registered");
        }

        Users user = new Users();
        // Logical check: If name is null, use SKUSER_...
        String username = (request.getName() == null || request.getName().isBlank()) 
            ? "SKUSER_" + request.getPhoneNumber().substring(request.getPhoneNumber().length() - 4)
            : request.getName();
            
        user.setUsername(username);
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setGender(request.getGender());
        user.setRole(request.getRole() != null ? request.getRole() : Role.USER);
        user.setRegistrationDate(LocalDateTime.now());
        user.setStatus(UserStatus.ACTIVE);
        user.setActive(true);

        return usersRepository.save(user);
    }

    @Override
    @Transactional
    public Users createAdmin(UserRegisterRequest request) {
        if (usersRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new RuntimeException("Phone number already exists");
        }

        Users admin = new Users();
        admin.setUsername(request.getName());
        admin.setEmail(request.getEmail());
        admin.setPhoneNumber(request.getPhoneNumber());
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setRole(Role.ADMIN);
        admin.setStatus(UserStatus.ACTIVE);
        admin.setActive(true);

        return usersRepository.save(admin);
    }

    @Override
    public List<Users> getAllUsers() {
        return usersRepository.findAll();
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        Users user = usersRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        // Production logic: Soft Delete
        user.setActive(false);
        user.setStatus(UserStatus.DEACTIVATED);
        usersRepository.save(user);
    }

    @Override
    @Transactional
    public Users updateUser(Long id, UserRegisterRequest request) {
        Users user = usersRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getName() != null) user.setUsername(request.getName());
        if (request.getEmail() != null) user.setEmail(request.getEmail());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return usersRepository.save(user);
    }
}

