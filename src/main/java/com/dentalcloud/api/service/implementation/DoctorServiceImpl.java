package com.dentalcloud.api.service.implementation;

import static com.dentalcloud.api.exception.ApiException.*;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.*;
import com.dentalcloud.api.service.mapper.*;
import java.time.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@lombok.RequiredArgsConstructor
@Transactional
public class DoctorServiceImpl implements DoctorService {
  private final DentalRepository db;

  @Override
  public Object list() {
    return db.list(
        """
        select d.id,d.nombre,d.color,e.nombre especialidad,d.especialidad_id,
        (d.activo and e.activo and coalesce(u.activo,?)) activo
        from doctores d join especialidades e on e.id=d.especialidad_id
        left join usuarios u on u.doctor_id=d.id
        where u.id is not null or ? or exists(select 1 from consultas c where c.doctor_id=d.id)
        or exists(select 1 from citas a where a.doctor_id=d.id)
        order by d.nombre
        """,
        db.demo(),
        db.demo());
  }
}
