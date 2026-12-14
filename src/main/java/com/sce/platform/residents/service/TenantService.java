package com.sce.platform.residents.service;

import com.sce.platform.residents.dto.CrearTenantResponse;
import com.sce.platform.residents.dto.OwnerInicialRequest;
import com.sce.platform.residents.dto.TenantRequest;
import com.sce.platform.residents.dto.TenantResponse;
import com.sce.platform.residents.dto.TenantUpdateRequest;
import com.sce.platform.residents.entity.Tenant;
import com.sce.platform.residents.enums.TenantEstado;
import com.sce.platform.residents.repository.TenantRepository;
import com.sce.platform.security.PasswordGenerator;
import com.sce.platform.users.dto.UsuarioRequest;
import com.sce.platform.users.entity.Usuario;
import com.sce.platform.users.entity.UsuarioTenant;
import com.sce.platform.users.enums.UsuarioTenantEstado;
import com.sce.platform.users.enums.UsuarioTenantRole;
import com.sce.platform.users.repository.UsuarioTenantRepository;
import com.sce.platform.users.service.UsuarioService;
import com.sce.platform.users.service.UsuarioTenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantService {
    private final UsuarioTenantRepository usuarioTenantRepository;
    private final TenantRepository tenantRepository;
    private final UsuarioTenantService usuarioTenantService;
    private final UsuarioService usuarioService;
    private final SlugGenerator slugGenerator;
    private final PasswordGenerator passwordGenerator;

    // Lista tenants excepto los que tienen baja lógica.
    @Transactional(readOnly = true)
    public List<TenantResponse> listar() {
        return tenantRepository
                .findByEstadoNotOrderByNombreAsc(TenantEstado.INACTIVE)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // Actualiza los campos permitidos y evita duplicar el RUC.
    @Transactional
    public TenantResponse actualizar(UUID id, TenantUpdateRequest request) {
        Tenant tenant = buscarTenantVisible(id);

        if (tenantRepository.existsByRucAndIdNot(request.getRuc(), id)) {
            throw new IllegalStateException("El RUC ya está registrado");
        }

        tenant.setNombre(request.getNombre());
        tenant.setRazonSocial(request.getRazonSocial());
        tenant.setRuc(request.getRuc());

        return convertirRespuesta(tenantRepository.save(tenant));
    }

    // Marca el tenant como inactivo para conservar su historial.
    @Transactional
    public void desactivar(UUID id) {
        Tenant tenant = buscarTenantVisible(id);
        tenant.setEstado(TenantEstado.INACTIVE);
        tenantRepository.save(tenant);
    }

    // Busca un tenant editable y responde como no encontrado si está inactivo.
    private Tenant buscarTenantVisible(UUID id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tenant no encontrado"
                ));

        if (tenant.getEstado() == TenantEstado.INACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Tenant no encontrado"
            );
        }
        return tenant;
    }

    // Convierte la entidad al formato público del API.
    private TenantResponse convertirRespuesta(Tenant tenant) {
        TenantResponse response = new TenantResponse();
        response.setId(tenant.getId());
        response.setNombre(tenant.getNombre());
        response.setRazonSocial(tenant.getRazonSocial());
        response.setRuc(tenant.getRuc());
        response.setSlug(tenant.getSlug());
        response.setEstado(tenant.getEstado());
        return response;
    }

    // Crea un tenant junto con el propietario inicial.
    @Transactional
    public CrearTenantResponse crear(TenantRequest request) {

        if (request.getUsuario() == null) {
            throw new IllegalArgumentException(
                 "Los datos del propietario son obligatorios"
            );
        }

        if (tenantRepository.existsByRuc(request.getRuc())) {
            throw new IllegalStateException("El tenant ya existe");
        }

        String slug = slugGenerator.generar(request.getNombre());

        if (tenantRepository.existsBySlug(slug)) {
            throw new IllegalStateException("El slug del tenant ya existe");
        }

        // 1. Crear el tenant.
        Tenant tenant = new Tenant();
        tenant.setNombre(request.getNombre());
        tenant.setRazonSocial(request.getRazonSocial());
        tenant.setRuc(request.getRuc());
        tenant.setSlug(slug);
        tenant.setEstado(TenantEstado.ACTIVE);

        Tenant tenantGuardado = tenantRepository.save(tenant);
        OwnerInicialRequest ownerRequest = request.getUsuario();

        // 2. Generar la contraseña temporal en el backend.
        String passwordTemporal = passwordGenerator.generar();

        // 3. Preparar los datos del propietario.
        UsuarioRequest usuarioRequest = new UsuarioRequest();
        usuarioRequest.setNombreUsuario(ownerRequest.getNombreUsuario());
        usuarioRequest.setCorreo(ownerRequest.getCorreo());
        usuarioRequest.setNombres(ownerRequest.getNombres());
        usuarioRequest.setApellidos(ownerRequest.getApellidos());
        usuarioRequest.setPassword(passwordTemporal);


        // 4. Crear el usuario.
        // UsuarioService se encarga de generar el hash.
        Usuario usuarioGuardado =
             usuarioService.crear(usuarioRequest);

        // 5. Asociar el propietario con el tenant.
        UsuarioTenant asociacion =
             usuarioTenantService.asociar(
                  tenantGuardado,
                  usuarioGuardado,
                  UsuarioTenantRole.OWNER
             );

        // 6. Construir la respuesta.
        CrearTenantResponse response = new CrearTenantResponse();

        // Ajustar este mapeo a los campos reales de TenantResponse.
        TenantResponse tenantResponse = new TenantResponse();
        tenantResponse.setId(tenantGuardado.getId());
        tenantResponse.setNombre(tenantGuardado.getNombre());
        tenantResponse.setRazonSocial(tenantGuardado.getRazonSocial());
        tenantResponse.setRuc(tenantGuardado.getRuc());
        tenantResponse.setSlug(tenantGuardado.getSlug());
        tenantResponse.setEstado(tenantGuardado.getEstado());

        response.setTenant(tenantResponse);

        CrearTenantResponse.UsuarioInicialResponse owner =
             new CrearTenantResponse.UsuarioInicialResponse();

        owner.setId(usuarioGuardado.getId().toString());
        owner.setNombreUsuario(usuarioGuardado.getNombreUsuario());
        owner.setCorreo(usuarioGuardado.getCorreo());
        owner.setNombres(usuarioGuardado.getNombres());
        owner.setApellidos(usuarioGuardado.getApellidos());
        owner.setCodigoSce(usuarioGuardado.getCodigoSce());
        owner.setIdentificadorSce(asociacion.getIdentificadorSce());
        owner.setRole(asociacion.getRole().name());

        response.setUsuario(owner);
        response.setPasswordTemporal(passwordTemporal);

        return response;
    }


    @Transactional
    public Usuario crearUsuarioParaTenant(
            Usuario creador,
            Tenant tenant,
            UsuarioRequest request,
            UsuarioTenantRole role
    ) {

        UsuarioTenant usuarioTenantCreador =
                usuarioTenantRepository
                        .findByIdUsuarioIdAndIdTenantId(
                                creador.getId(),
                                tenant.getId()
                        )
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "El usuario no pertenece al tenant"
                                )
                        );

        if (usuarioTenantCreador.getEstado()
                != UsuarioTenantEstado.ACTIVE) {

            throw new IllegalStateException(
                    "El usuario no tiene una membresía activa"
            );
        }

        UsuarioTenantRole roleCreador =
                usuarioTenantCreador.getRole();

        if (!roleCreador.puedeCrear(role)) {

            throw new IllegalStateException(
                    "El usuario no tiene permisos para crear "
                            + "un usuario con rol " + role
            );
        }

        UsuarioRequest usuario = new UsuarioRequest();

        usuario.setNombreUsuario(
                request.getNombreUsuario()
        );

        usuario.setCorreo(
                request.getCorreo()
        );

        usuario.setNombres(
                request.getNombres()
        );

        usuario.setApellidos(
                request.getApellidos()
        );

        Usuario usuarioCreado =
                usuarioService.crear(
                        usuario
                );

        usuarioTenantService.asociar(
                tenant,
                usuarioCreado,
                role
        );

        return usuarioCreado;
    }


}
