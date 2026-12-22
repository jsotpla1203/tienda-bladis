package com.tienda.bladis.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tienda.bladis.dtos.UsuarioResumenDto;
import com.tienda.bladis.enums.EstadoPedido;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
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


    public Pedido() {
    }

    public Pedido(Usuario usuario, EstadoPedido estado, String direccionEnvio, BigDecimal subtotal, BigDecimal gastoEnvio, BigDecimal total, List<LineaPedido> lineas) {
        this.codigo = "PED-" + LocalDate.now().getYear() + "-" + String.format("%04d", id);
        this.usuario = usuario;
        this.fecha = LocalDate.now();
        this.estado = estado;
        this.direccionEnvio = direccionEnvio;
        this.subtotal = subtotal;
        this.gastoEnvio = gastoEnvio;
        this.total = total;
        this.lineas = lineas;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public void setDireccionEnvio(String direccionEnvio) {
        this.direccionEnvio = direccionEnvio;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public void setGastoEnvio(BigDecimal gastoEnvio) {
        this.gastoEnvio = gastoEnvio;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public void setLineas(List<LineaPedido> lineas) {
        this.lineas = lineas;
    }

    public Integer getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public String getDireccionEnvio() {
        return direccionEnvio;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getGastoEnvio() {
        return gastoEnvio;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public List<LineaPedido> getLineas() {
        return lineas;
    }
}
