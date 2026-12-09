package es.daw.gimnasiojdbc.repository;

import es.daw.gimnasiojdbc.model.Socio;

import java.util.List;
import java.util.Optional;

public interface SocioRepository extends GenericRepository<Socio, Integer> {

    /** El código es la clave de negocio: el usuario identifica los socios por él. */
    Optional<Socio> findByCodigo(String codigo);

    /** Cuántos socios tiene un monitor. Lo usa MonitorService antes de borrar. */
    int countByMonitorId(Integer monitorId);

}