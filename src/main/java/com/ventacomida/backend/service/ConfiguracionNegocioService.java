package com.ventacomida.backend.service;

import com.ventacomida.backend.dto.request.ConfiguracionNegocioRequest;
import com.ventacomida.backend.dto.response.ConfiguracionNegocioResponse;
import com.ventacomida.backend.entity.ConfiguracionNegocio;
import com.ventacomida.backend.mapper.DtoMapper;
import com.ventacomida.backend.repository.ConfiguracionNegocioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConfiguracionNegocioService {

    private final ConfiguracionNegocioRepository configuracionRepository;
    private final DtoMapper dtoMapper;

    @Transactional
    public ConfiguracionNegocioResponse obtener() {
        ConfiguracionNegocio config = configuracionRepository.findTopByOrderByIdAsc()
                .orElseGet(() -> configuracionRepository.save(ConfiguracionNegocio.builder()
                        .nombreComercial("Pizzería & Burger House")
                        .build()));
        return dtoMapper.toConfiguracionResponse(config);
    }

    @Transactional
    public ConfiguracionNegocioResponse actualizar(ConfiguracionNegocioRequest request) {
        ConfiguracionNegocio config = configuracionRepository.findTopByOrderByIdAsc()
                .orElseGet(() -> ConfiguracionNegocio.builder().build());

        config.setNombreComercial(request.nombreComercial().trim());
        config.setLogoUrl(request.logoUrl() != null ? request.logoUrl().trim() : null);
        config.setTelefono(request.telefono() != null ? request.telefono().trim() : null);
        config.setEmailContacto(request.emailContacto() != null ? request.emailContacto().trim() : null);
        config.setDireccion(request.direccion() != null ? request.direccion().trim() : null);
        config.setDescripcion(request.descripcion() != null ? request.descripcion().trim() : null);

        return dtoMapper.toConfiguracionResponse(configuracionRepository.save(config));
    }
}
