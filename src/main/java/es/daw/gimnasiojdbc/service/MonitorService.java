package es.daw.gimnasiojdbc.service;

import es.daw.gimnasiojdbc.exception.RecursoNoEncontradoException;
import es.daw.gimnasiojdbc.model.Monitor;
import es.daw.gimnasiojdbc.repository.MonitorRepository;
import es.daw.gimnasiojdbc.repository.SocioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MonitorService {

    private final MonitorRepository monitorRepository;
    private final SocioRepository socioRepository;


    public List<Monitor> listar() {
        return monitorRepository.findAll();
    }

    public Monitor buscarPorId(Integer id) {
        return monitorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el monitor indicado"));
    }

    public Monitor crear(Monitor monitor) {
        monitor.setNombre(monitor.getNombre().trim());
        monitorRepository.save(monitor);
        return monitor;
    }

    public Monitor actualizar(Monitor monitor) {
        buscarPorId(monitor.getId());
        monitor.setNombre(monitor.getNombre().trim());
        monitorRepository.update(monitor);
        return monitor;
    }

    /**
     * Borra el monitor y devuelve cuántos socios tenía.
     * Los socios NO se borran aquí: lo hace la BD por el ON DELETE CASCADE.
     * Por eso hay que contarlos antes: después ya no existen.
     */
    public int borrar(Integer id) {
        buscarPorId(id);
        int numSocios = socioRepository.countByMonitorId(id);
        monitorRepository.delete(id);
        return numSocios;
    }
}