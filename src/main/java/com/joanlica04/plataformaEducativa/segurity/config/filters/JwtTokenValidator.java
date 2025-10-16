package com.joanlica04.plataformaEducativa.segurity.config.filters;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.joanlica04.plataformaEducativa.utils.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

//mediante el extends establecemos que es un filtro que se tiene que ejecutar siempre
@RequiredArgsConstructor
public class JwtTokenValidator extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final AuthenticationEntryPoint authEntryPoint;

    @Override
    //importante: el nonnull debe ser de sringframework, no lombok
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ")) {
            //en el encabezado antes del token viene la palabra bearer (esquema de autenticación)
            //por lo que debemos sacarlo
            String jwtToken = header.substring(7).trim(); //son 7 letras + 1 espacio, asiq empieza desde la 7º.
            try {
                DecodedJWT decodedJWT = jwtUtils.validateToken(jwtToken);

                //si el token es válido, le concedemos el acceso
                String username = jwtUtils.extractUsername(decodedJWT);
                //me devuelve claim, necesito pasarlo a String
                List<String> authoritiesClaim = jwtUtils.getSpecificClaim(decodedJWT, "authorities")
                        .asList(String.class);

                //Si está ok, hay que setearlo en el Context Holder
                //Para eso tengo que convertirlos a GrantedAuthority
                Collection<? extends GrantedAuthority> authoritiesList =
                        (authoritiesClaim == null ? List.<String>of() : authoritiesClaim).stream()
                                .map(SimpleGrantedAuthority::new)
                                .toList();

                // Creamos el objeto Authentication
                Authentication authentication = new UsernamePasswordAuthenticationToken(username, null, authoritiesList);

                //Si se valida el token, le damos acceso al usuario en el context holder
                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);
                SecurityContextHolder.setContext(context);
            } catch (JWTVerificationException ex) {
                // Token inválido/expirado/config rota -> no autenticamos
                SecurityContextHolder.clearContext();
                authEntryPoint.commence(
                        request, response,
                        new InsufficientAuthenticationException("Invalid token", ex)
                );
                return;
            }

        }
        // si no viene token, va al siguiente filtro
        // Tira error si el endpoint exige auth
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Si es preflight (OPTIONS con cabeceras CORS), NO ejecutes el filtro JWT
        return CorsUtils.isPreFlightRequest(request);
    }
}