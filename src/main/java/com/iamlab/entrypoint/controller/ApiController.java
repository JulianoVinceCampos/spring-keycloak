package com.iamlab.entrypoint.controller;

import com.iamlab.application.usecase.GetCurrentUserUseCase;
import com.iamlab.domain.model.UserPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final GetCurrentUserUseCase getCurrentUserUseCase;

    public ApiController(GetCurrentUserUseCase getCurrentUserUseCase) {
        this.getCurrentUserUseCase = getCurrentUserUseCase;
    }

    @GetMapping("/public")
    public ResponseEntity<Map<String, String>> publicEndpoint() {
        return ResponseEntity.ok(Map.of("message", "Public access"));
    }

    @GetMapping("/user")
    public ResponseEntity<Map<String, Object>> userEndpoint(Authentication authentication) {
        UserPrincipal user = getCurrentUserUseCase.execute(authentication);
        return ResponseEntity.ok(Map.of(
            "message", "Authenticated access",
            "username", user.username(),
            "roles", user.roles()
        ));
    }

    @GetMapping("/admin")
    public ResponseEntity<Map<String, Object>> adminEndpoint(Authentication authentication) {
        UserPrincipal user = getCurrentUserUseCase.execute(authentication);
        return ResponseEntity.ok(Map.of(
            "message", "Admin access granted",
            "username", user.username(),
            "roles", user.roles()
        ));
    }
}
