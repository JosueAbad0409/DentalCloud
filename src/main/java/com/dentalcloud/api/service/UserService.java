package com.dentalcloud.api.service;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import java.util.*;
import org.springframework.http.*;

public interface UserService {
  Object users();

  Object unlinked();

  Object update(UUID id, UserEditRequestDto request);

  Object create(UserRequestDto request);

  Object status(UUID id, ActiveRequestDto request);
}
