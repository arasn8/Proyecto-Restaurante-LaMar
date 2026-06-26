package com.proyecto.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPedido estado;

    @Column(nullable = false)
    private Double total;

    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetallePedido> detalles = new ArrayList<>();

    // MESA OPCIONAL
    @ManyToOne
    @JoinColumn(name = "mesa_id")
    private Mesa mesa;

    // MOZO OPCIONAL
    @ManyToOne
    @JoinColumn(name = "mozo_id")
    private Usuario mozo;

    // TIPO DE PEDIDO
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPedido tipo;

    // DATOS DELIVERY
    private String direccionEntrega;
    private String telefonoEntrega;

    // DATOS RESERVA MESA
    private Integer cantidadPersonas;
    private LocalDateTime fechaReserva;

    public Pedido() {}

    public enum TipoPedido {
        MESA,
        DELIVERY
    }

    public enum EstadoPedido {
        PENDIENTE,
    	CONFIRMADO,
        EN_PROCESO,
        LISTO,
        EN_CAMINO,
        ENTREGADO,
        CANCELADO,
        RESERVA_MESA
    }
    public void setId(Integer id) {
        this.id = id;
    }

    // GETTERS Y SETTERS CORRECTOS

    public Integer getId() {
        return id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public List<DetallePedido> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetallePedido> detalles) {
        this.detalles.clear();

        if (detalles != null) {
            for (DetallePedido detalle : detalles) {
                detalle.setPedido(this);
                this.detalles.add(detalle);
            }
        }
    }

    public Mesa getMesa() {
        return mesa;
    }

    public void setMesa(Mesa mesa) {
        this.mesa = mesa;
    }

    public Usuario getMozo() {
        return mozo;
    }

    public void setMozo(Usuario mozo) {
        this.mozo = mozo;
    }

    public TipoPedido getTipo() {
        return tipo;
    }

    public void setTipo(TipoPedido tipo) {
        this.tipo = tipo;
    }

    public String getDireccionEntrega() {
        return direccionEntrega;
    }

    public void setDireccionEntrega(String direccionEntrega) {
        this.direccionEntrega = direccionEntrega;
    }

    public String getTelefonoEntrega() {
        return telefonoEntrega;
    }

    public void setTelefonoEntrega(String telefonoEntrega) {
        this.telefonoEntrega = telefonoEntrega;
    }

    public Integer getCantidadPersonas() {
        return cantidadPersonas;
    }

    public void setCantidadPersonas(Integer cantidadPersonas) {
        this.cantidadPersonas = cantidadPersonas;
    }

    public LocalDateTime getFechaReserva() {
        return fechaReserva;
    }

    public void setFechaReserva(LocalDateTime fechaReserva) {
        this.fechaReserva = fechaReserva;
    }
}