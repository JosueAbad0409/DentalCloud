package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.OdontogramaDientes;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OdontogramaDientesRepository extends JpaRepository<OdontogramaDientes, UUID> {}
