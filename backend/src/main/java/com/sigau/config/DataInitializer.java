package com.sigau.config;

import com.sigau.common.Estados;
import com.sigau.demanda.OrigenDemanda;
import com.sigau.usuario.Roles;
import com.sigau.usuario.Usuario;
import com.sigau.usuario.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    private static final String EMAIL_ADMIN = "admin@sigau.com";

    @Bean
    public CommandLineRunner inicializarDatos(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbc) {

        return args -> {
            actualizarCatalogos(jdbc);
            asegurarAdministrador(usuarioRepository, passwordEncoder);
        };
    }

    // Deja las bases ya creadas con los mismos catálogos que seed.sql.
    private void actualizarCatalogos(JdbcTemplate jdbc) {

        asegurarRol(jdbc, Roles.INSPECTOR,
                Roles.NOMBRE_INSPECTOR, "Inspector de arbolado");
        asegurarRol(jdbc, Roles.ADMINISTRATIVO,
                Roles.NOMBRE_ADMINISTRATIVO, "Personal administrativo");
        asegurarRol(jdbc, Roles.ADMINISTRADOR,
                Roles.NOMBRE_ADMINISTRADOR, "Administrador del sistema");

        jdbc.update("""
                DELETE FROM origen_demanda
                WHERE nombre = 'PLANIFICACION'
                  AND NOT EXISTS (
                      SELECT 1 FROM demanda d
                      WHERE d.origen_id = origen_demanda.id)
                """);

        OrigenDemanda.TEXTOS.forEach((nombre, texto) -> jdbc.update(
                "UPDATE origen_demanda SET descripcion = ? WHERE nombre = ?",
                texto, nombre));

        jdbc.update(
                "UPDATE derivacion SET estado = ? WHERE estado <> ?",
                Estados.DERIVACION_DERIVADA, Estados.DERIVACION_DERIVADA);

        jdbc.update(
                "UPDATE verificacion SET resultado = ? WHERE resultado = 'OBSERVADA'",
                Estados.VERIFICACION_NO_APROBADA);
    }

    private void asegurarRol(
            JdbcTemplate jdbc, int id, String nombre, String descripcion) {

        Integer existentes = jdbc.queryForObject(
                "SELECT COUNT(*) FROM rol WHERE id = ?", Integer.class, id);

        if (existentes == null || existentes == 0) {
            jdbc.update(
                    "INSERT INTO rol (id, nombre, descripcion) VALUES (?, ?, ?)",
                    id, nombre, descripcion);
        }
    }

    private void asegurarAdministrador(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        var existente = usuarioRepository.findByEmail(EMAIL_ADMIN);

        if (existente.isEmpty()) {

            String password = System.getenv("SIGAU_ADMIN_PASSWORD");

            if (password == null || password.isBlank()) {
                throw new IllegalStateException(
                        "Debe configurar la variable SIGAU_ADMIN_PASSWORD "
                                + "para crear el usuario administrador.");
            }

            Usuario usuario = new Usuario();

            usuario.setNombre("Administrador");
            usuario.setApellido("SIGAU");
            usuario.setEmail(EMAIL_ADMIN);
            usuario.setPasswordHash(passwordEncoder.encode(password));
            usuario.setRolId(Roles.ADMINISTRADOR);
            usuario.setActivo(true);

            usuarioRepository.save(usuario);
            return;
        }

        // Antes existía un solo rol administrativo que también gestionaba
        // usuarios. Si todavía no hay ningún administrador activo, la cuenta
        // inicial pasa a serlo para no quedar sin quien gestione usuarios.
        if (!usuarioRepository.existsByRolIdAndActivoTrue(Roles.ADMINISTRADOR)) {
            Usuario admin = existente.get();
            admin.setRolId(Roles.ADMINISTRADOR);
            admin.setActivo(true);
            usuarioRepository.save(admin);
        }
    }
}
