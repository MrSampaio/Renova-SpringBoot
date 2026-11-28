package com.renova.renova.features.auth;

import com.renova.renova.features.auth.dto.EmployeeRegistrationRequest;
import com.renova.renova.features.user.User;
import com.renova.renova.features.user.UserRepository;
import com.renova.renova.features.user.UserRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService implements UserDetailsService {

    @Autowired
    UserRepository repository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return repository.findByEmail(username);
    }

    public void registerEmployee(EmployeeRegistrationRequest data) {
        String normalizedEmail = data.email().trim().toLowerCase();

        if (this.repository.findByEmail(normalizedEmail) != null) {
            throw new IllegalArgumentException("Já existe um usuário cadastrado com este e-mail.");
        }

        String encryptedPassword = passwordEncoder.encode(data.password());
        String cleanPhone = (data.phone() != null && !data.phone().isBlank())
                ? data.phone().trim()
                : null;

        User newEmployee = new User(
                normalizedEmail,
                encryptedPassword,
                data.name().trim(),
                cleanPhone,
                UserRole.EMPLOYEE
        );

        this.repository.save(newEmployee);
    }
}