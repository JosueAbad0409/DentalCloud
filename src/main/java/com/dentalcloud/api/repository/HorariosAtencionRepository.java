package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.HorariosAtencion;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HorariosAtencionRepository extends JpaRepository<HorariosAtencion, UUID> {
  List<HorariosAtencion> findAllByOrderByDia();
}
