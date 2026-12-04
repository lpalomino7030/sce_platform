package com.sce.platform.security;

import com.sce.platform.users.enums.PlatformRole;
import com.sce.platform.users.enums.UsuarioTenantRole;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {
    private static final String ISSUER = "sce-platform";
    private final SecretKey secretKey;
    private final JwtProperties properties;

    public JwtService(JwtProperties properties) {
        if (properties.secret() == null || properties.secret().isBlank()) {
            throw new IllegalStateException("JWT_SECRET no está configurado");
        }
        this.properties = properties;
        this.secretKey = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateTenantToken(UUID usuarioId, UUID tenantId, UsuarioTenantRole role) {
        return crearTokenBase(usuarioId, AuthContext.TENANT)
             .claim("tenantId", tenantId.toString())
             .claim("tenantRole", role.name())
             .compact();
    }

    public String generatePlatformToken(UUID usuarioId, PlatformRole role) {
        return crearTokenBase(usuarioId, AuthContext.PLATFORM)
             .claim("platformRole", role.name())
             .compact();
    }

    private JwtBuilder crearTokenBase(UUID usuarioId, AuthContext context) {
        Instant ahora = Instant.now();

        return Jwts.builder()
             .subject(usuarioId.toString())
             .issuer(ISSUER)
             .issuedAt(Date.from(ahora))
             .expiration(Date.from(ahora.plus(properties.expirationMinutes(), ChronoUnit.MINUTES)))
             .claim("context", context.name())
             .signWith(secretKey, Jwts.SIG.HS512);
    }
}