package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.Usuarios;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuariosRepository extends JpaRepository<Usuarios, UUID> {
  Optional<Usuarios> findByEmailIgnoreCase(String email);
}
