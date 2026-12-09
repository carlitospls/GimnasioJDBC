package es.daw.gimnasiojdbc.mapper;

import es.daw.gimnasiojdbc.dto.MonitorDto;
import es.daw.gimnasiojdbc.model.Monitor;
import org.springframework.stereotype.Component;

/** Convierte entre MonitorDto y Monitor. Solo convierte: no usa servicios ni repositorios. */
@Component
public class MonitorMapper {

    public MonitorDto toDto(Monitor monitor) {
        MonitorDto dto = new MonitorDto();
        dto.setId(monitor.getId());
        dto.setNombre(monitor.getNombre());
        return dto;
    }

    public Monitor toModelEntity(MonitorDto dto) {
        return new Monitor(dto.getId(), dto.getNombre());
    }
}
