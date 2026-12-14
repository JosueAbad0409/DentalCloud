package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.OdontogramaSuperficies;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OdontogramaSuperficiesRepository
    extends JpaRepository<OdontogramaSuperficies, UUID> {}
