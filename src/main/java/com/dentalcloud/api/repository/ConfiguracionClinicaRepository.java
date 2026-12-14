package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.ConfiguracionClinica;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConfiguracionClinicaRepository
    extends JpaRepository<ConfiguracionClinica, Integer> {}
