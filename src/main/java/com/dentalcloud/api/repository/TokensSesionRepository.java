package com.dentalcloud.api.repository;

import com.dentalcloud.api.model.TokensSesion;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TokensSesionRepository extends JpaRepository<TokensSesion, UUID> {}
