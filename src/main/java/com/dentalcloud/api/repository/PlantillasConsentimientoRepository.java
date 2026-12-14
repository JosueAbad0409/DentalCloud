package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.PlantillasConsentimiento;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlantillasConsentimientoRepository
    extends JpaRepository<PlantillasConsentimiento, UUID> {
  List<PlantillasConsentimiento> findByActivoTrueOrderByNombre();
}
