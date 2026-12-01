package com.tienda.bladis.services;

import com.tienda.bladis.dtos.*;
import com.tienda.bladis.enums.Direccion;
import com.tienda.bladis.enums.EstadoPedido;
import com.tienda.bladis.exceptions.AvisosPedidoException;
import com.tienda.bladis.exceptions.ConflictoException;
import com.tienda.bladis.exceptions.FormatoInvalidoException;
import com.tienda.bladis.exceptions.RecursoNoEncontradoException;
import com.tienda.bladis.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sound.sampled.Line;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService {

    @Autowired
    private UsuarioActualService usuarioActualService;

    @Autowired
    private CarritoService carritoService;

    @Autowired
    private VideojuegoService videojuegoService;

    private List<Pedido> pedidos = new ArrayList<>();

    public PedidoDto confirmarPedido(DireccionDto direccionDto) {

        CarritoDto carrito = carritoService.verCarrito();

        if(carrito.getLineas().size() == 0) {
            throw new ConflictoException("Carrito vacio");
        }

        if(carrito.getAvisos().size() > 0) {
            throw new AvisosPedidoException(carrito.getAvisos());
        }

        Usuario usuario = usuarioActualService.getUsuarioActual();
        String direccion = direccionDto == null || direccionDto.getDireccionEnvio().trim().length() < 10
                        ? usuario.getDireccionEnvio() : direccionDto.getDireccionEnvio();

        Pedido pedido = new Pedido (
                usuario,
                EstadoPedido.PENDIENTE,
                direccion,
                carrito.getSubtotal(),
                carrito.getGastosEnvio(),
                carrito.getTotal(),
                devolverLineasPedido(carrito)
        );

        pedidos.add(pedido);

        carritoService.vaciarCarrito();

        return crearPedidoDto(pedido);
    }

    public List<PedidoDto> filtrarPorEstado(EstadoPedido estado) {

        List<Pedido> pedidosDtos = pedidos.stream()
                .filter(p -> estado == null ||
                        p.getEstado().equals(estado))
                .toList();

        return crearListaPedidoDto(pedidosDtos);
    }

    public PedidoDto devolverPedidoCliente(Integer id) {

        return crearPedidoDto(buscarPedidoCliente(id));
    }

    public void cancelarPedido(Integer id) {

        Pedido pedido = buscarPedidoCliente(id);

        if(pedido.getEstado().puedeCambiarA(EstadoPedido.CANCELADO)) {

            pedido.setEstado(EstadoPedido.CANCELADO);

            for (LineaPedido linea:pedido.getLineas()) {
                linea.getVideojuego().setStock(linea.getVideojuego().getStock()+linea.getCantidad());
            }

        } else {
            throw new ConflictoException(
                    "No se puede cambiar el pedido de " + pedido.getEstado() + " a " + EstadoPedido.CANCELADO
            );
        }
    }

    public List<PedidoDto> filtrarPedidos(FiltrosPedidoDto filtros) {

        if(filtros.getDesde() != null && filtros.getHasta() != null && filtros.getDesde().isAfter(filtros.getHasta())) {
            throw new FormatoInvalidoException("La fecha desde tiene que estar antes que hasta");
        }

        List<Pedido> pedidosList = pedidos.stream()
                .filter(p -> filtros.getEstadoPedido() == null ||
                        p.getEstado().equals(filtros.getEstadoPedido()))
                .filter(p -> filtros.getDesde() == null ||
                        p.getFecha().compareTo(filtros.getDesde()) >= 0)
                .filter(p -> filtros.getHasta() == null ||
                        p.getFecha().compareTo(filtros.getHasta()) <= 0)
                .filter(p -> filtros.getEmail() == null ||
                        p.getUsuario().getEmail().equals(filtros.getEmail()))
                .toList();

        if(pedidosList.size() == 0) {
            throw new RecursoNoEncontradoException("No se ha encontrado ningun pedido con esos filtros");
        }

        return crearListaPedidoDto(pedidosList);
    }

    public PedidoDto devolverPedidoAdmin(Integer id) {

        return crearPedidoDto(buscarPedidoAdmin(id));
    }

    public void cambiarEstado(Integer id, EstadoPedidoDto estado) {

        Pedido pedido = buscarPedidoAdmin(id);

        if(pedido.getEstado().puedeCambiarA(estado.getEstadoPedido())) {
            pedido.setEstado(estado.getEstadoPedido());
        } else {
            throw new ConflictoException(
                    "No se puede cambiar el pedido de " + pedido.getEstado() + " a " + estado.getEstadoPedido()
            );
        }
    }

    private Pedido buscarPedidoAdmin(Integer id) {

        return pedidos.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoException("No se ha encontrado un pedido con ID " + id));
    }

    private Pedido buscarPedidoCliente(Integer id) {

        Usuario usuario = usuarioActualService.getUsuarioActual();

        for (Pedido pedidoBuscar:pedidos) {

            if(pedidoBuscar.getId().equals(id)) {

                if(pedidoBuscar.getUsuario().getId().equals(usuario.getId())) {
                    return pedidoBuscar;
                } else {
                    throw new RecursoNoEncontradoException("Pedido no encontrado");
                }
            }
        }

        throw new RecursoNoEncontradoException("Pedido no encontrado");
    }

    private List<LineaPedidoDto> crearLineasPedidoDto(List<LineaPedido> lineas) {

        List<LineaPedidoDto> lineasPedido = new ArrayList<>();

        for (LineaPedido lineaPedido:lineas) {
            lineasPedido.add(new LineaPedidoDto(
                    lineaPedido.getNombreProducto(),
                    lineaPedido.getVideojuego().getPlataforma(),
                    lineaPedido.getVideojuego().getImagenUrl(),
                    lineaPedido.getPrecioUnitario(),
                    lineaPedido.getCantidad(),
                    lineaPedido.getSubtotal()
            ));
        }

        return lineasPedido;
    }

    private PedidoDto crearPedidoDto(Pedido pedido) {

        return new PedidoDto(
                pedido.getId(),
                pedido.getCodigo(),
                crearUsuarioDto(),
                pedido.getFecha(),
                pedido.getEstado(),
                pedido.getDireccionEnvio(),
                pedido.getSubtotal(),
                pedido.getGastoEnvio(),
                pedido.getTotal(),
                crearLineasPedidoDto(pedido.getLineas())
        );
    }

    private UsuarioResumenDto crearUsuarioDto() {

        return new UsuarioResumenDto(
                usuarioActualService.getUsuarioActual().getId(),
                usuarioActualService.getUsuarioActual().getNombre(),
                usuarioActualService.getUsuarioActual().getEmail(),
                usuarioActualService.getUsuarioActual().getDireccionEnvio()
        );
    }


    private List<PedidoDto> crearListaPedidoDto(List<Pedido> pedidos) {

        List<PedidoDto> pedidosDtos = new ArrayList<>();

        for (Pedido pedido:pedidos) {
            pedidosDtos.add(crearPedidoDto(pedido));
        }

        return pedidosDtos;
    }

    private List<LineaPedido> devolverLineasPedido(CarritoDto carrito) {

        List<LineaPedido> lineas = new ArrayList<>();

        for(LineaCarritoDto linea:carrito.getLineas()) {

            for(Videojuego videojuego:videojuegoService.videojuegos) {

                if(videojuego.getId().equals(linea.getVideojuegoId())) {

                    videojuego.setStock(videojuego.getStock() - linea.getCantidad());

                    BigDecimal subtotal = videojuego.getPrecio().multiply(BigDecimal.valueOf(linea.getCantidad()));

                    lineas.add(new LineaPedido(
                            videojuego,
                            videojuego.getNombre(),
                            videojuego.getPrecio(),
                            linea.getCantidad(),
                            subtotal
                    ));
                }
            }
        }

        return lineas;
    }
}
