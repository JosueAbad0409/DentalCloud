package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.Pacientes;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PacientesRepository extends JpaRepository<Pacientes, UUID> {
  Optional<Pacientes> findByIdAndEliminadoElIsNull(UUID id);
}
