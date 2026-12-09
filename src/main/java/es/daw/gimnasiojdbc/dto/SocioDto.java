package es.daw.gimnasiojdbc.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Datos del socio entre la vista y el controlador.
 *
 * - No lleva id: el id del socio no se publica nunca.
 * - edicion: false = alta, true = edición. Viaja oculto en el formulario.
 * - monitorId: lo que envía el select.
 * - monitorNombre: solo para mostrar en el listado.
 */
@Data
@NoArgsConstructor
public class SocioDto {

    // Con @NotNull + @Pattern, un campo vacío da un único error.
    // Con @NotBlank + @Pattern saldrían dos errores a la vez.
    @NotNull(message = "{socio.codigo.formato}")
    @Pattern(regexp = "\\d{8}", message = "{socio.codigo.formato}")
    private String codigo;

    private boolean edicion;

    @NotBlank(message = "{socio.nombre.obligatorio}")
    @Size(max = 150, message = "{socio.nombre.tamanio}")
    private String nombre;

    @NotNull(message = "{socio.monitor.obligatorio}")
    private Integer monitorId;

    private String monitorNombre;

    // El navegador envía la fecha como 2026-11-03.
    // @DateTimeFormat le indica a Spring ese formato, tanto al recibir el dato
    // como al escribirlo en el <input type="date"> al editar.
    @NotNull(message = "{socio.fecha.obligatoria}")
    @PastOrPresent(message = "{socio.fecha.futura}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaAlta;

    @NotNull(message = "{socio.sesiones.obligatorio}")
    @Min(value = 0, message = "El valor debe estar entre 0 y 20")
    @Max(value = 20, message = "El valor debe estar entre 0 y 20")
    private Integer sesiones;
}
