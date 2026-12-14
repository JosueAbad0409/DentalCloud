package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.Citas;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CitasRepository extends JpaRepository<Citas, UUID> {}
