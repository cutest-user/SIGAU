package com.sigau.usuario.service;

import com.sigau.common.exception.RecursoDuplicadoException;
import com.sigau.common.exception.RecursoNoEncontradoException;
import com.sigau.common.exception.ReglaNegocioException;
import com.sigau.config.UsuarioActual;
import com.sigau.usuario.Roles;
import com.sigau.usuario.dto.UsuarioRequestDTO;
import com.sigau.usuario.Usuario;
import com.sigau.usuario.dto.UsuarioResponseDTO;
import com.sigau.usuario.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioActual usuarioActual;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            UsuarioActual usuarioActual) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuarioActual = usuarioActual;
    }

    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    public UsuarioResponseDTO buscarPorId(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "No se encontró el usuario con ID: " + id
                        )
                );

        return convertirADTO(usuario);
    }

    public Usuario guardar(Usuario usuario) {
        usuario.setPasswordHash(
                passwordEncoder.encode(usuario.getPasswordHash())
        );

        return usuarioRepository.save(usuario);
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    private UsuarioResponseDTO convertirADTO(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getEmail(),
                usuario.getRolId(),
                usuario.getActivo()
        );
    }

    public UsuarioResponseDTO crear(UsuarioRequestDTO request) {

        String email = request.getEmail().trim().toLowerCase();

        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria.");
        }

        if (usuarioRepository.findByEmail(email).isPresent()) {
            throw new RecursoDuplicadoException(
                    "Ya existe un usuario registrado con ese email."
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNombre(request.getNombre().trim());
        usuario.setApellido(request.getApellido().trim());
        usuario.setEmail(email);
        usuario.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );
        usuario.setRolId(request.getRolId());
        usuario.setActivo(
                request.getActivo() == null || request.getActivo()
        );

        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        return convertirADTO(usuarioGuardado);
    }
    public UsuarioResponseDTO actualizar(
            Integer id,
            UsuarioRequestDTO request) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "No se encontró el usuario con ID: " + id
                        )
                );

        String email = request.getEmail().trim().toLowerCase();

        boolean quedaActivo = request.getActivo() == null
                ? Boolean.TRUE.equals(usuario.getActivo())
                : request.getActivo();

        verificarQueNoSeQuitaAccesoPropio(usuario, request.getRolId(), quedaActivo);
        verificarQueQuedaUnAdministrador(usuario, request.getRolId(), quedaActivo);

        if (usuarioRepository.existsByEmailAndIdNot(email, id)) {

            throw new RecursoDuplicadoException(
                    "El email ya está registrado por otro usuario."
            );
        }

        usuario.setNombre(request.getNombre().trim());
        usuario.setApellido(request.getApellido().trim());
        usuario.setEmail(email);
        usuario.setRolId(request.getRolId());

        if (request.getActivo() != null) {
            usuario.setActivo(request.getActivo());
        }

        if (request.getPassword() != null
                && !request.getPassword().isBlank()) {

            usuario.setPasswordHash(
                    passwordEncoder.encode(request.getPassword())
            );
        }

        Usuario actualizado = usuarioRepository.save(usuario);

        return convertirADTO(actualizado);
    }

    private void verificarQueNoSeQuitaAccesoPropio(
            Usuario usuario, Integer rolNuevo, boolean quedaActivo) {

        if (!usuario.getId().equals(usuarioActual.id())) {
            return;
        }

        if (!quedaActivo) {
            throw new ReglaNegocioException(
                    "No podés dar de baja tu propio usuario.");
        }

        if (!Integer.valueOf(Roles.ADMINISTRADOR).equals(rolNuevo)) {
            throw new ReglaNegocioException(
                    "No podés quitarte el rol de administrador.");
        }
    }

    private void verificarQueQuedaUnAdministrador(
            Usuario usuario, Integer rolNuevo, boolean quedaActivo) {

        boolean eraAdministradorActivo =
                Integer.valueOf(Roles.ADMINISTRADOR).equals(usuario.getRolId())
                        && Boolean.TRUE.equals(usuario.getActivo());

        boolean sigueSiendolo =
                Integer.valueOf(Roles.ADMINISTRADOR).equals(rolNuevo) && quedaActivo;

        if (eraAdministradorActivo && !sigueSiendolo
                && usuarioRepository.countByRolIdAndActivoTrue(Roles.ADMINISTRADOR) <= 1) {
            throw new ReglaNegocioException(
                    "Tiene que quedar al menos un administrador activo.");
        }
    }
}
