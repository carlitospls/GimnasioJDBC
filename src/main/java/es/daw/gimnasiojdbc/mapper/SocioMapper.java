package es.daw.gimnasiojdbc.mapper;

import es.daw.gimnasiojdbc.dto.SocioDto;
import es.daw.gimnasiojdbc.model.Monitor;
import es.daw.gimnasiojdbc.model.Socio;
import org.springframework.stereotype.Component;

/** Convierte entre SocioDto y Socio. Solo convierte: no usa servicios ni repositorios. */
@Component
public class SocioMapper {

    /** Un socio que viene de la BD ya existe: si se abre su formulario, es una edición. */
    public SocioDto toDto(Socio socio) {
        SocioDto dto = new SocioDto();
        dto.setCodigo(socio.getCodigo());
        dto.setEdicion(true);
        dto.setNombre(socio.getNombre());
        dto.setMonitorId(socio.getMonitor().getId());
        dto.setMonitorNombre(socio.getMonitor().getNombre());
        dto.setFechaAlta(socio.getFechaAlta());
        dto.setSesiones(socio.getSesiones());
        return dto;
    }

    /**
     * El Socio resultante no está completo:
     * - id es null, porque el DTO no lo lleva.
     * - El monitor solo lleva su id.
     * SocioService se encarga de completarlo.
     */
    public Socio toModelEntity(SocioDto dto) {
        Monitor monitor = new Monitor(dto.getMonitorId(), null);
        return new Socio(null, dto.getCodigo(), dto.getNombre(), monitor, dto.getFechaAlta(), dto.getSesiones());
    }
}
