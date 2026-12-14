package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.ProcedimientosConsulta;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProcedimientosConsultaRepository
    extends JpaRepository<ProcedimientosConsulta, UUID> {}
