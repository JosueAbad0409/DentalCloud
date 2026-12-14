package com.dentalcloud.api;

import static org.junit.jupiter.api.Assertions.*;

import com.dentalcloud.api.service.mapper.Ecuador;
import org.junit.jupiter.api.Test;

class EcuadorTest {
  @Test
  void moduloDiez() {
    assertTrue(Ecuador.cedula("1710034065"));
    assertFalse(Ecuador.cedula("1710034064"));
  }

  @Test
  void provinciaLongitudTipo() {
    for (String s : new String[] {"0010034065", "1790034065", "2510034065", "123", "abcdefghij"})
      assertFalse(Ecuador.cedula(s));
  }
}
