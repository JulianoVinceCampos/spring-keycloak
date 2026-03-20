package com.iamlab.application.usecase;

import com.iamlab.domain.model.UserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GetCurrentUserUseCase {

    public UserPrincipal execute(Authentication authentication) {
        Jwt jwt = (Jwt) authentication.getPrincipal();

        String username = jwt.getClaimAsString("preferred_username");

        // Keycloak stores realm roles under realm_access.roles
        var realmAccess = jwt.getClaimAsMap("realm_access");
        Set<String> roles = Set.of();

        if (realmAccess != null && realmAccess.get("roles") instanceof List<?> rawRoles) {
            roles = rawRoles.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .collect(Collectors.toSet());
        }

        return new UserPrincipal(username, roles);
    }
}
