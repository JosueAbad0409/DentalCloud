package com.dentalcloud.api.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.UUID;

public record SessionUser(
    UUID id, String email, String nombre, String rol, UUID doctor_id, @JsonIgnore UUID sid) {
  public static SessionUser current() {
    var auth =
        org.springframework.security.core.context.SecurityContextHolder.getContext()
            .getAuthentication();
    return auth != null && auth.getPrincipal() instanceof SessionUser u ? u : null;
  }
}
