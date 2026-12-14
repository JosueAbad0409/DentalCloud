package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.RecuperacionContrasenas;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RecuperacionContrasenasRepository
    extends JpaRepository<RecuperacionContrasenas, UUID> {}
