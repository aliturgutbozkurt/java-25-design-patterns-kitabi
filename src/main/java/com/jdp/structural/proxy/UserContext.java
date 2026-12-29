package com.jdp.structural.proxy;

import java.util.Objects;

public record UserContext(String username, Role role) {
    public UserContext {
        Objects.requireNonNull(username, "username boş olamaz");
        Objects.requireNonNull(role, "role boş olamaz");
    }
}
