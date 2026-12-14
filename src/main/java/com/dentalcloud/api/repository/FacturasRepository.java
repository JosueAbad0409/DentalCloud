package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.Facturas;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FacturasRepository extends JpaRepository<Facturas, UUID> {}
