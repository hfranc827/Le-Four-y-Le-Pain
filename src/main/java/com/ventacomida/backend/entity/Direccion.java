package com.ventacomida.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "direcciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Direccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(length = 60)
    private String alias;

    @Column(name = "direccion_completa", nullable = false, length = 255)
    private String direccionCompleta;

    @Column(length = 255)
    private String referencia;

    @Builder.Default
    @Column(nullable = false)
    private boolean principal = false;

    @Builder.Default
    @Column(nullable = false)
    private boolean activa = true;
}
