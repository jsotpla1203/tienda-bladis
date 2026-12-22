package com.tienda.bladis.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tienda.bladis.dtos.UsuarioResumenDto;
import com.tienda.bladis.enums.EstadoPedido;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 20)
    private String codigo;

    @Column
    private LocalDate fecha;

    @Column
    private EstadoPedido estado;

    @Column(length = 255)
    private String direccionEnvio;

    @Column(scale = 2, precision = 10)
    private BigDecimal subtotal;

    @Column(scale = 2, precision = 10)
    private BigDecimal gastoEnvio;

    @Column(scale = 2, precision = 10)
    private BigDecimal total;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LineaPedido> lineas = new ArrayList<>();
}
