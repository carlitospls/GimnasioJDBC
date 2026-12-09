package es.daw.gimnasiojdbc.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Fila de la tabla MONITOR.
 * POJO sin anotaciones: ni de persistencia ni de validación.
 * Las validaciones del formulario están en MonitorDto.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Monitor {

    private Integer id;
    private String nombre;
}