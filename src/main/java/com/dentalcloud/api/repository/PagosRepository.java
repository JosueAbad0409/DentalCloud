package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.Pagos;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PagosRepository extends JpaRepository<Pagos, UUID> {
  List<Pagos> findByFacturaIdOrderByFecha(UUID facturaId);
}
