package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.ConsentimientosPacientes;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConsentimientosPacientesRepository
    extends JpaRepository<ConsentimientosPacientes, UUID> {
  List<ConsentimientosPacientes> findByPacienteIdOrderByCreadoElDesc(UUID pacienteId);
}
