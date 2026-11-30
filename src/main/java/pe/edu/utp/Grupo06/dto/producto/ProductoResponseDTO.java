package pe.edu.utp.Grupo06.dto.producto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pe.edu.utp.Grupo06.model.enums.UnidadMedida;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductoResponseDTO {
    private Long id;
    private String codigo;
    private String nombre;
    private String marca;
    private String descripcion;
    private BigDecimal precioCompra;
    private BigDecimal precioVenta;
    private Integer stockActual;
    private Integer stockReservado;
    private Integer stockDisponible;
    private Integer stockMinimo;
    private Boolean estado;
    private Long categoriaId;
    private String categoriaNombre;
    private Long proveedorId;
    private String proveedorRazonSocial;
    private UnidadMedida unidadMedida;
    private Boolean bajoStock;

    public ProductoResponseDTO(Long id, String codigo, String nombre, String marca, String descripcion,
                               BigDecimal precioCompra, BigDecimal precioVenta, Integer stockActual,
                               Integer stockMinimo, Boolean estado, Long categoriaId, String categoriaNombre,
                               Long proveedorId, String proveedorRazonSocial, UnidadMedida unidadMedida,
                               Boolean bajoStock) {
        this(id, codigo, nombre, marca, descripcion, precioCompra, precioVenta, stockActual, 0,
                stockActual != null ? stockActual : 0, stockMinimo, estado, categoriaId, categoriaNombre,
                proveedorId, proveedorRazonSocial, unidadMedida, bajoStock);
    }
}
