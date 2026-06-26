package com.proyecto.config;

import com.proyecto.model.Rol;
import com.proyecto.model.Usuario;
import com.proyecto.service.RolService;
import com.proyecto.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RolService rolService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        crearRolSiNoExiste("ROLE_ADMIN");
        crearRolSiNoExiste("ROLE_CLIENTE");
        crearRolSiNoExiste("ROLE_COCINERO");
        crearRolSiNoExiste("ROLE_MOZO");

        crearUsuarioSiNoExiste("Administrador", "admin@restaurante.com", "1234", "ROLE_ADMIN");
        crearUsuarioSiNoExiste("Cocinero", "cocinero@restaurante.com", "1234", "ROLE_COCINERO");
        crearUsuarioSiNoExiste("Mozo", "mozo@restaurante.com", "1234", "ROLE_MOZO");

        System.out.println("DATOS INICIALES VERIFICADOS");
    }

    private void crearRolSiNoExiste(String nombreRol) {
        if (rolService.buscarPorNombreOptional(nombreRol).isEmpty()) {
            Rol rol = new Rol();
            rol.setNombre(nombreRol);
            rolService.guardarRol(rol);
        }
    }

    private void crearUsuarioSiNoExiste(String nombre, String email, String password, String nombreRol) {
        if (usuarioService.obtenerUsuarioPorEmail(email).isEmpty()) {

            Rol rol = rolService.buscarPorNombre(nombreRol);

            Usuario usuario = new Usuario();
            usuario.setNombre(nombre);
            usuario.setEmail(email);
            usuario.setPassword(passwordEncoder.encode(password));
            usuario.setRol(rol);

            usuarioService.guardarUsuario(usuario);
        }
    }
}