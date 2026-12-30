package com.sce.platform.auth.service;

import com.sce.platform.auth.dto.*;
import com.sce.platform.residents.enums.TenantEstado;
import com.sce.platform.security.AuthContext;
import com.sce.platform.security.JwtService;
import com.sce.platform.security.SelectionTokenService;
import com.sce.platform.users.entity.Usuario;
import com.sce.platform.users.entity.UsuarioPlataforma;
import com.sce.platform.users.enums.UsuarioEstado;
import com.sce.platform.users.entity.UsuarioTenant;
import com.sce.platform.users.enums.UsuarioTenantEstado;
import com.sce.platform.users.repository.UsuarioPlataformaRepository;
import com.sce.platform.users.repository.UsuarioRepository;
import com.sce.platform.users.repository.UsuarioTenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {
    private static final String ERROR_CREDENCIALES = "Credenciales inválidas";

    private final UsuarioRepository usuarioRepository;
    private final UsuarioPlataformaRepository usuarioPlataformaRepository;
    private final UsuarioTenantRepository usuarioTenantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SelectionTokenService selectionTokenService;

    public ResultadoAutenticacion autenticar(LoginRequest request) {
        String identificador = request.getUsername().trim();

        ResultadoAutenticacion resultado = identificador.contains("@")
             ? autenticarPorIdentificadorEmpresa(identificador)
             : autenticarPorUsuarioGlobal(identificador);

        validarUsuarioYPassword(resultado.getUsuario(), request.getPassword());
        return resultado;
    }


    public LoginResponse login(LoginRequest request) {
        ResultadoAutenticacion autenticacion = autenticar(request);
        Usuario usuario = autenticacion.getUsuario();
        UsuarioTenant usuarioTenant = autenticacion.getUsuarioTenant();

        LoginResponse response = crearRespuestaBase(usuario);

        // 1. Verificar si es usuario de Plataforma
        Optional<UsuarioPlataforma> plataformaOpt = usuarioPlataformaRepository.findByUsuario_UsuarioId(usuario.getUsuarioId());
        if (plataformaOpt.isPresent()) {
            configurarLoginPlataforma(response, usuario.getUsuarioId(), plataformaOpt.get());
            return response;
        }

        // 2. Si no es plataforma, es contexto Tenant
        response.setContext(AuthContext.TENANT);

        // Caso A: Inició sesión directo con identificador de empresa (ej. juan@empresa.com)
        if (usuarioTenant != null) {
            configurarLoginTenantUnico(response, usuario.getUsuarioId(), usuarioTenant);
            return response;
        }

        // Caso B: Inició sesión con usuario global, buscamos sus empresas activas
        List<UsuarioTenant> relacionesActivas = obtenerRelacionesActivas(usuario);
        if (relacionesActivas.isEmpty()) {
            throw new IllegalStateException("El usuario no tiene ningún tenant activo");
        }

        if (relacionesActivas.size() == 1) {
            configurarLoginTenantUnico(response, usuario.getUsuarioId(), relacionesActivas.getFirst());
        } else {
            configurarSeleccionMultipleTenants(response, usuario.getUsuarioId(), relacionesActivas);
        }

        return response;
    }

    public TokenResponse seleccionarTenant(TenantSeleccionadoRequest request) {
        UUID usuarioId = selectionTokenService.validateAndGetUsuarioId(request.getSelectionToken());

        if (!usuarioRepository.existsById(usuarioId)) {
            throw new IllegalStateException("El usuario no existe");
        }

        UsuarioTenant usuarioTenant = usuarioTenantRepository
             .findByIdUsuarioIdAndIdTenantId(usuarioId, request.getTenantId())
             .orElseThrow(() -> new IllegalStateException("El usuario no pertenece al tenant seleccionado"));

        validarRelacionTenantActiva(usuarioTenant, "La relación o el tenant no están activos");

        String token = jwtService.generateTenantToken(
             usuarioId,
             usuarioTenant.getTenant().getTenantId(),
             usuarioTenant.getRole()
        );

        TokenResponse response = new TokenResponse();
        response.setToken(token);
        return response;
    }

    public Optional<UsuarioTenant> datosIdentificador(String identificador) {
        return usuarioTenantRepository.findByIdentificadorSce(identificador);
    }

    public List<UsuarioTenant> obtenerRelacionesActivas(Usuario usuario) {
        return usuarioTenantRepository.findByUsuario(usuario).stream()
             .filter(relacion -> relacion.getEstado() == UsuarioTenantEstado.ACTIVE
                  && relacion.getTenant().getEstado() == TenantEstado.ACTIVE)
             .toList();
    }

    // =========================================================
    // MÉTODOS PRIVADOS DE APOYO (Para hacer legible el código)
    // =========================================================

    private ResultadoAutenticacion autenticarPorIdentificadorEmpresa(String identificador) {
        UsuarioTenant usuarioTenant = usuarioTenantRepository.findByIdentificadorSce(identificador)
             .orElseThrow(() -> new IllegalStateException(ERROR_CREDENCIALES));

        validarRelacionTenantActiva(usuarioTenant, ERROR_CREDENCIALES);

        ResultadoAutenticacion resultado = new ResultadoAutenticacion();
        resultado.setUsuario(usuarioTenant.getUsuario());
        resultado.setUsuarioTenant(usuarioTenant);
        return resultado;
    }

    private ResultadoAutenticacion autenticarPorUsuarioGlobal(String identificador) {
        Usuario usuario = usuarioRepository.findByNombreUsuario(identificador)
             .orElseThrow(() -> new IllegalStateException(ERROR_CREDENCIALES));

        ResultadoAutenticacion resultado = new ResultadoAutenticacion();
        resultado.setUsuario(usuario);
        return resultado;
    }

    private void validarUsuarioYPassword(Usuario usuario, String rawPassword) {
        if (usuario.getEstado() != UsuarioEstado.ACTIVE) {
            throw new IllegalStateException(ERROR_CREDENCIALES);
        }
        if (!passwordEncoder.matches(rawPassword, usuario.getPasswordHash())) {
            throw new IllegalStateException(ERROR_CREDENCIALES);
        }
    }

    private void validarRelacionTenantActiva(UsuarioTenant relacion, String mensajeError) {
        if (relacion.getEstado() != UsuarioTenantEstado.ACTIVE) {
            throw new IllegalStateException(mensajeError);
        }
        if (relacion.getTenant().getEstado() != TenantEstado.ACTIVE) {
            throw new IllegalStateException(mensajeError);
        }
    }

    private LoginResponse crearRespuestaBase(Usuario usuario) {
        LoginResponse response = new LoginResponse();
        response.setUsuarioId(usuario.getUsuarioId());
        response.setNombres(usuario.getNombres());
        response.setNombreUsuario(usuario.getNombreUsuario());
        return response;
    }

    private void configurarLoginPlataforma(LoginResponse response, UUID usuarioId, UsuarioPlataforma plataforma) {
        String token = jwtService.generatePlatformToken(usuarioId, plataforma.getRolePlataforma());
        response.setContext(AuthContext.PLATFORM);
        response.setPlatformRole(plataforma.getRolePlataforma());
        response.setToken(token);
    }

    private void configurarLoginTenantUnico(LoginResponse response, UUID usuarioId, UsuarioTenant relacion) {
        String token = jwtService.generateTenantToken(
             usuarioId,
             relacion.getTenant().getTenantId(),
             relacion.getRole()
        );
        response.setTenantSeleccionado(mapearTenant(relacion));
        response.setToken(token);
    }

    private void configurarSeleccionMultipleTenants(LoginResponse response, UUID usuarioId, List<UsuarioTenant> relaciones) {
        List<TenantDisponibleResponse> tenantsDto = relaciones.stream()
             .map(this::mapearTenant)
             .toList();

        String selectionToken = selectionTokenService.generateToken(usuarioId);

        response.setTenants(tenantsDto);
        response.setSelectionToken(selectionToken);
    }

    private TenantDisponibleResponse mapearTenant(UsuarioTenant relacion) {
        TenantDisponibleResponse dto = new TenantDisponibleResponse();
        dto.setId(relacion.getTenant().getTenantId());
        dto.setNombre(relacion.getTenant().getNombre());
        dto.setRole(relacion.getRole());
        return dto;
    }
}
