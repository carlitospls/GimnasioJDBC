package es.daw.gimnasiojdbc.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Fila de la tabla SOCIO.
 *
 * - id: clave técnica. Se usa internamente y no se publica.
 * - codigo: clave de negocio. Es lo que ve el usuario y lo que viaja en las URL.
 * - monitor: objeto completo, no el INT de la columna monitor_id.
 * - fechaAlta: LocalDate, una fecha sin hora ni zona horaria,
 *   que es el equivalente en Java al tipo DATE de la base de datos.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Socio {

    private Integer id;
    private String codigo;
    private String nombre;
    private Monitor monitor;
    private LocalDate fechaAlta;
    private Integer sesiones;

}
