package com.dentalcloud.api.security.jwt;

import com.dentalcloud.api.dto.response.SessionUser;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

@lombok.RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
  private final JwtGenerator jwt;
  private final JdbcTemplate db;
  private final Map<String, Integer> counts = new HashMap<>();
  private long window;

  private synchronized boolean allowed(String ip, boolean auth) {
    long minute = System.currentTimeMillis() / 60000;
    if (minute != window) {
      counts.clear();
      window = minute;
    }
    return counts.merge(ip + ":" + auth, 1, Integer::sum) <= (auth ? 30 : 240);
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws ServletException, IOException {
    String path = req.getRequestURI();
    if (path.startsWith("/api/v1/")
        && !allowed(req.getRemoteAddr(), path.startsWith("/api/v1/auth/"))) {
      res.setStatus(429);
      res.setContentType("application/json");
      res.getWriter().write("{\"error\":\"Demasiadas solicitudes\"}");
      return;
    }
    String h = req.getHeader("Authorization");
    if (h != null && h.startsWith("Bearer "))
      try {
        var c = jwt.read(h.substring(7));
        var users =
            db.query(
                """
                select u.id,u.email,u.nombre,u.rol,u.doctor_id,t.id sid from usuarios u
                join tokens_sesion t on t.usuario_id=u.id left join doctores d on d.id=u.doctor_id
                where u.id=? and t.id=? and u.activo and (u.doctor_id is null or d.activo)
                and t.revocado_el is null and t.expira_el>now()
                """,
                (rs, i) ->
                    new SessionUser(
                        rs.getObject(1, UUID.class),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getObject(5, UUID.class),
                        rs.getObject(6, UUID.class)),
                UUID.fromString(c.getSubject()),
                UUID.fromString(c.getId()));
        if (!users.isEmpty()) {
          var u = users.getFirst();
          SecurityContextHolder.getContext()
              .setAuthentication(
                  new UsernamePasswordAuthenticationToken(
                      u,
                      null,
                      List.of(
                          new SimpleGrantedAuthority("ROLE_" + u.rol().toUpperCase(Locale.ROOT)))));
        }
      } catch (io.jsonwebtoken.JwtException | IllegalArgumentException ignored) {
        SecurityContextHolder.clearContext();
      }
    chain.doFilter(req, res);
  }
}
