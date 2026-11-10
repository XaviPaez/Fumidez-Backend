package com.fumidez.app.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.fumidez.Usuarios.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);
        try {
            var jwt = jwtService.verify(token);

            System.out.println("JWT subject: " + jwt.getSubject());

            var usuario = usuarioRepository.findByCorreo(jwt.getSubject());

            System.out.println("Usuario encontrado: " + (usuario != null));

            if (usuario != null &&
                    SecurityContextHolder.getContext().getAuthentication() == null) {

                String tipo = usuario.getTipo() == null
                        ? "USUARIO"
                        : usuario.getTipo().toUpperCase();

                var auth = new UsernamePasswordAuthenticationToken(
                        usuario.getCorreo(),
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + tipo))
                );

                SecurityContextHolder.getContext().setAuthentication(auth);

                System.out.println("Rol autenticado: ROLE_" + tipo);
            }

        } catch (JWTVerificationException e) {

            System.out.println("JWT INVALIDO: " + e.getMessage());

            SecurityContextHolder.clearContext();
        }
        filterChain.doFilter(request, response);
    }
}
