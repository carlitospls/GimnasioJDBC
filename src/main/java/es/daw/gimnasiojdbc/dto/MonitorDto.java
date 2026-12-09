package es.daw.gimnasiojdbc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Datos del monitor entre la vista y el controlador.
 * El id viaja porque el monitor no tiene clave de negocio: lo necesitan las URL
 * de edición y borrado y el value del select. Nunca se muestra como dato.
 */
@Data
@NoArgsConstructor
public class MonitorDto {

    private Integer id;      // null = alta, con valor = edición

    @NotBlank(message = "{monitor.nombre.obligatorio}")
    @Size(max = 100, message = "{monitor.nombre.tamanio}")
    private String nombre;
}