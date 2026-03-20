package com.iamlab.domain.model;

import java.util.Set;

public record UserPrincipal(String username, Set<String> roles) {

    public boolean hasRole(String role) {
        return roles.contains(role);
    }
}
