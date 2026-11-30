package com.renova.renova.features.user;

import com.renova.renova.features.user.dto.UpdateProfileRequest;
import com.renova.renova.features.user.dto.UserResponse;
import com.renova.renova.security.TokenService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "${app.frontend.url:http://localhost:4200}", allowCredentials = "true")
public class UserController {

    @Value("${app.cookie.secure:false}")
    private boolean cookieSecure;

    @Value("${app.cookie.same-site:Lax}")
    private String cookieSameSite;

    @Autowired
    private UserService userService;

    @Autowired
    private TokenService tokenService;

    // retorna os dados do usuario logado
    @GetMapping("/me")
    public ResponseEntity<User> getMyProfile(@AuthenticationPrincipal User loggedUser) {
        if (loggedUser == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(userService.getProfile(loggedUser.getEmail()));
    }

    // atualiza os dados do usuario logado
    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMyProfile(
            @AuthenticationPrincipal User authenticatedUser,
            @RequestBody @Valid UpdateProfileRequest data,
            HttpServletResponse response
    ) {
        if (authenticatedUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User updatedUser = userService.updateProfile(authenticatedUser, data);

        // renova o cookie JWT caso o e-mail tenha sido alterado
        String newToken = tokenService.generateToken(updatedUser);
        ResponseCookie cookie = ResponseCookie.from("jwt_token", newToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(7200)
                .sameSite(cookieSameSite)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok(UserResponse.from(updatedUser));
    }
}