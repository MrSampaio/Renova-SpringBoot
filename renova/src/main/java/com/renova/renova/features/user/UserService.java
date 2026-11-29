package com.renova.renova.features.user;

import com.renova.renova.features.user.dto.UpdateProfileRequest;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User getProfile(String email) {
        return userRepository.findByEmail(email);
    }



    @Transactional
    public User updateProfile(User authenticatedUser, UpdateProfileRequest data) {
        User user = userRepository.findById(authenticatedUser.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));

        String normalizedEmail = data.email().trim().toLowerCase();

        // verifica se outro usuário já utiliza o novo e-mail
        User existingWithEmail = (User) userRepository.findByEmail(normalizedEmail);
        if (existingWithEmail != null && !existingWithEmail.getUserId().equals(user.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este e-mail já está em uso por outra conta."
            );
        }

        user.setName(data.name().trim());
        user.setEmail(normalizedEmail);

        String digitsOnlyPhone = (data.phone() != null)
                ? data.phone().replaceAll("\\D", "")
                : "";
        user.setPhone(digitsOnlyPhone.isEmpty() ? null : digitsOnlyPhone);

        // atualização opcional de senha
        if (data.newPassword() != null && !data.newPassword().isBlank()) {
            if (data.currentPassword() == null || data.currentPassword().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Informe sua senha atual para definir uma nova senha."
                );
            }

            if (!passwordEncoder.matches(data.currentPassword(), user.getPassword())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "A senha atual está incorreta."
                );
            }

            if (data.newPassword().length() < 6) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "A nova senha deve ter no mínimo 6 caracteres."
                );
            }

            user.setPassword(passwordEncoder.encode(data.newPassword()));
        }

        return userRepository.save(user);
    }
}