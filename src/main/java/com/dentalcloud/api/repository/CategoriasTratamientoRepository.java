package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.CategoriasTratamiento;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriasTratamientoRepository
    extends JpaRepository<CategoriasTratamiento, UUID> {
  List<CategoriasTratamiento> findAllByOrderByNombre();
}
