package org.example.Entities;


import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.example.Entities.Enum.EstadoCompra;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Compra")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class Compra extends Base{
    private String codigoSeguimiento;

    @ManyToOne
    private Direccion direccionEnvio;

    @Enumerated(EnumType.STRING)
    private EstadoCompra estadoCompra;

    @Column(name = "fecha_compra", updatable = false)
    private LocalDateTime fechaCompra;

    private boolean direccionUsuario;

    @ManyToOne
    private CodigoDescuento codigoDescuento;

    private BigDecimal total;

    @ManyToOne
    private Usuario usuario;

    @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    @JsonManagedReference
    private List<DetalleCompra> detalles = new ArrayList<>();

    @Override
    public String toString() {
        return "Compra{id=" + getId() + ", total=" + total + ", fechaCompra=" + fechaCompra + "}";
    }


    public void calcularTotal() throws Exception {
        try {
            System.out.println("Estoy acaaa inicio calcularTotal()");

            BigDecimal totalBruto = BigDecimal.ZERO;

            for (DetalleCompra d : detalles) {
                Producto producto = d.getProducto();
                BigDecimal precioOriginal = BigDecimal.valueOf(producto.getPrecio());
                BigDecimal precioFinal = precioOriginal;

                Descuento descuento = producto.getDescuento();
                if (descuento != null) {
                    LocalDate hoy = LocalDate.now();
                    boolean valido = true;

                    if (descuento.getFechaInicio() != null && hoy.isBefore(descuento.getFechaInicio())) {
                        valido = false;
                    }
                    if (descuento.getFechaFin() != null && hoy.isAfter(descuento.getFechaFin())) {
                        valido = false;
                    }

                    if (valido) {
                        BigDecimal porcentaje = BigDecimal.valueOf(descuento.getValor());
                        BigDecimal montoDescuento = precioOriginal.multiply(porcentaje).divide(BigDecimal.valueOf(100));
                        precioFinal = precioOriginal.subtract(montoDescuento);
                    }
                }

                d.setPrecioUnitario(precioFinal);
                totalBruto = totalBruto.add(precioFinal.multiply(BigDecimal.valueOf(d.getCantidad())));
            }

            System.out.println("Total bruto calculado: " + totalBruto);

            if (codigoDescuento != null) {
                LocalDate hoy = LocalDate.now();
                boolean valido = true;

                if (codigoDescuento.getFechaInicio() != null && hoy.isBefore(codigoDescuento.getFechaInicio())) valido = false;
                if (codigoDescuento.getFechaFin() != null && hoy.isAfter(codigoDescuento.getFechaFin())) valido = false;

                if (valido) {
                    BigDecimal porcentaje = BigDecimal.valueOf(codigoDescuento.getPorcentajeDescuento());
                    BigDecimal descuento = totalBruto.multiply(porcentaje).divide(BigDecimal.valueOf(100));
                    BigDecimal tope = BigDecimal.valueOf(codigoDescuento.getTope());

                    if (descuento.compareTo(tope) > 0) {
                        descuento = tope;
                    }
                    totalBruto = totalBruto.subtract(descuento);
                }
            }

            this.total = totalBruto.setScale(2, RoundingMode.HALF_UP);
            System.out.println("Total final calculado: " + this.total);

        } catch (Exception e) {
            throw new Exception("Error en calcularTotal(): " + e.getMessage(), e);
        }
    }
    @PrePersist
    protected void onCreate() {
        this.fechaCompra = LocalDateTime.now();
    }



}
