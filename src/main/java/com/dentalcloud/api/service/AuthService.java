package com.dentalcloud.api.service;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import java.util.*;
import org.springframework.http.*;

public interface AuthService {
  LoginResponseDto login(LoginRequestDto request);

  LoginResponseDto refresh(RefreshRequestDto request);

  Object logout();

  SessionUser me();

  Object forgot(ForgotRequestDto request);

  Object verify(VerifyRequestDto request);

  Object reset(ResetRequestDto request);

  Object change(ChangeRequestDto request);
}
