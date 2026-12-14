package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.ArchivosPacientes;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ArchivosPacientesRepository extends JpaRepository<ArchivosPacientes, UUID> {}
