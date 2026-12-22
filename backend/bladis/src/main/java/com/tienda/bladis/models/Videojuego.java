package com.tienda.bladis.models;

import com.tienda.bladis.enums.Plataforma;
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
@Table(name = "videojuegos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Videojuego {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 30, unique = true)
    private String sku;

    @Column(length = 100)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(scale = 2, precision = 10)
    private BigDecimal precio;

    @Column
    private Integer stock;

    @Column(length = 255)
    private String imagenUrl;

    @Column
    private Boolean activo;

    @Column
    private Boolean destacado;

    @Column
    private LocalDate fechaAlta;

    @Column
    @Enumerated(EnumType.STRING)
    private Plataforma plataforma;

    @Column(length = 30)
    private String desarrolladora;

    @OneToMany(mappedBy = "videojuego")
    private List<LineaCarrito> lineaCarritos = new ArrayList<>();

    @OneToMany(mappedBy = "videojuego")
    private List<LineaPedido> lineaPedidos = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;
}
