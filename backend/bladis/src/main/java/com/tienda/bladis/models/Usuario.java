package com.tienda.bladis.models;

import com.tienda.bladis.enums.Rol;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 128, unique = true)
    private String uid;

    @Column(length = 100, unique = true)
    private String email;

    @Column(length = 100)
    private String nombre;

    @Column(length = 255)
    private String direccionEnvio;

    @Column
    @Enumerated(EnumType.STRING)
    private Rol rol;

    @Column(length = 20)
    private String fechaAlta;

    @OneToOne(mappedBy = "usuario")
    private Carrito carrito;

    @OneToMany(mappedBy = "usuario")
    private List<Pedido> pedidos = new ArrayList<>();

}