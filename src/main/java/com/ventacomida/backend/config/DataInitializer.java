package com.ventacomida.backend.config;

import com.ventacomida.backend.entity.ConfiguracionNegocio;
import com.ventacomida.backend.entity.Usuario;
import com.ventacomida.backend.enums.RolUsuario;
import com.ventacomida.backend.repository.ConfiguracionNegocioRepository;
import com.ventacomida.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ConfiguracionNegocioRepository configuracionNegocioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.admin.nombres:Administrador}")
    private String adminNombres;

    @Value("${app.admin.apellidos:Principal}")
    private String adminApellidos;

    @Value("${app.admin.telefono:999999999}")
    private String adminTelefono;

    @Override
    @Transactional
    public void run(String... args) {
        inicializarAdministrador();
        inicializarConfiguracionNegocio();
    }

    private void inicializarAdministrador() {
        if (!usuarioRepository.existsByEmailIgnoreCase(adminEmail)) {
            Usuario admin = Usuario.builder()
                    .nombres(adminNombres)
                    .apellidos(adminApellidos)
                    .email(adminEmail.toLowerCase())
                    .password(passwordEncoder.encode(adminPassword))
                    .telefono(adminTelefono)
                    .rol(RolUsuario.ADMINISTRADOR)
                    .activo(true)
                    .build();
            usuarioRepository.save(admin);
            log.info("Cuenta inicial de administrador creada para {}", adminEmail);
        }
    }

    private void inicializarConfiguracionNegocio() {
        if (configuracionNegocioRepository.count() == 0) {
            ConfiguracionNegocio config = ConfiguracionNegocio.builder()
                    .nombreComercial("Pizzería & Burger House")
                    .telefono("01-555-0100")
                    .emailContacto("contacto@ventacomida.local")
                    .direccion("Av. Principal 123")
                    .descripcion("Pizzas artesanales, hamburguesas a la parrilla, bebidas, complementos y combos.")
                    .build();
            configuracionNegocioRepository.save(config);
            log.info("Configuración inicial del negocio creada");
        }
    }
}
