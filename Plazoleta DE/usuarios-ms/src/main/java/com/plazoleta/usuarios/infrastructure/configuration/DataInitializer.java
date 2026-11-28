package com.plazoleta.usuarios.infrastructure.configuration;

import com.plazoleta.usuarios.domain.model.NombreRol;
import com.plazoleta.usuarios.infrastructure.out.jpa.entity.RolEntity;
import com.plazoleta.usuarios.infrastructure.out.jpa.entity.UsuarioEntity;
import com.plazoleta.usuarios.infrastructure.out.jpa.repository.RolRepository;
import com.plazoleta.usuarios.infrastructure.out.jpa.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Al arrancar crea los 4 roles y un administrador inicial (no hay endpoint público para crear admins). */
@Component
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminCorreo;
    private final String adminClave;

    public DataInitializer(RolRepository rolRepository, UsuarioRepository usuarioRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${plazoleta.admin.correo}") String adminCorreo,
                           @Value("${plazoleta.admin.clave}") String adminClave) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminCorreo = adminCorreo;
        this.adminClave = adminClave;
    }

    @Override
    public void run(String... args) {
        for (NombreRol nombre : NombreRol.values()) {
            if (rolRepository.findByNombre(nombre).isEmpty()) {
                RolEntity rol = new RolEntity();
                rol.setNombre(nombre);
                rol.setDescripcion("Rol " + nombre.name().toLowerCase());
                rolRepository.save(rol);
            }
        }
        if (!usuarioRepository.existsByCorreo(adminCorreo)) {
            UsuarioEntity admin = new UsuarioEntity();
            admin.setNombre("Administrador");
            admin.setApellido("Plazoleta");
            admin.setNumeroDocumento("1000000000");
            admin.setCelular("+573000000000");
            admin.setFechaNacimiento(LocalDate.of(1990, 1, 1));
            admin.setCorreo(adminCorreo);
            admin.setClave(passwordEncoder.encode(adminClave));
            admin.setRol(rolRepository.findByNombre(NombreRol.ADMINISTRADOR).orElseThrow());
            usuarioRepository.save(admin);
        }
    }
}
