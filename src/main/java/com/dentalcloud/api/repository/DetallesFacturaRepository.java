package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.DetallesFactura;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetallesFacturaRepository extends JpaRepository<DetallesFactura, UUID> {
  List<DetallesFactura> findByFacturaId(UUID facturaId);
}
