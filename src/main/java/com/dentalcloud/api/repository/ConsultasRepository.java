package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.Consultas;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConsultasRepository extends JpaRepository<Consultas, UUID> {}
