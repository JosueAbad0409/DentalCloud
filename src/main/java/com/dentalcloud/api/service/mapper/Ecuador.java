package com.dentalcloud.api.service.mapper;

public final class Ecuador {
  private Ecuador() {}

  public static boolean cedula(String s) {
    if (s == null || !s.matches("(0[1-9]|1[0-9]|2[0-4]|30)[0-5][0-9]{7}")) return false;
    int sum = 0;
    for (int i = 0; i < 9; i++) {
      int v = (s.charAt(i) - '0') * (i % 2 == 0 ? 2 : 1);
      sum += v > 9 ? v - 9 : v;
    }
    return (10 - sum % 10) % 10 == s.charAt(9) - '0';
  }
}
