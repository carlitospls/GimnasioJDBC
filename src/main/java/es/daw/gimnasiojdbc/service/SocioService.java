package es.daw.gimnasiojdbc.service;

import es.daw.gimnasiojdbc.exception.BonoCompletoException;
import es.daw.gimnasiojdbc.exception.CodigoDuplicadoException;
import es.daw.gimnasiojdbc.exception.RecursoNoEncontradoException;
import es.daw.gimnasiojdbc.exception.SinSesionesException;
import es.daw.gimnasiojdbc.model.Monitor;
import es.daw.gimnasiojdbc.model.Socio;
import es.daw.gimnasiojdbc.repository.MonitorRepository;
import es.daw.gimnasiojdbc.repository.SocioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SocioService {

    private final SocioRepository socioRepository;
    private final MonitorRepository monitorRepository;



    /** Todos los filtros son opcionales. */
    /** Todos los filtros son opcionales: si llega null, ese filtro no se aplica. */
    public List<Socio> buscar(Integer monitorId, Integer anioDesde, Integer anioHasta, String nombre, Integer limite, String orden, boolean veteranos, boolean conSesiones) {

        LocalDate fechaVeteranos = LocalDate.now().minusYears(10);
        if (limite == null) {
            limite = socioRepository.findAll().size();
        }
        Comparator<Socio> comparador;

        if("nombre".equalsIgnoreCase(orden)){
            comparador = Comparator.comparing(Socio::getNombre);
        } else if ("sesiones".equalsIgnoreCase(orden)) {
            comparador = Comparator.comparing(Socio::getSesiones).reversed().thenComparing(Socio::getNombre);
        }else {
            comparador = Comparator.comparing(Socio::getFechaAlta).reversed();
        }

        return socioRepository.findAll().stream()
                .filter(s -> monitorId == null || s.getMonitor().getId().equals(monitorId))
                .filter(s -> anioDesde == null || s.getFechaAlta().getYear() >= anioDesde)
                .filter(s -> anioHasta == null || s.getFechaAlta().getYear() <= anioHasta)
                .filter(s -> nombre == null || s.getNombre().toLowerCase().contains(nombre.toLowerCase()))
                .filter(s -> !veteranos || s.getFechaAlta().isBefore(fechaVeteranos))
                .filter(s -> !conSesiones || s.getSesiones() >= 1)
                .sorted(comparador).limit(limite)
                .toList();
    }

    public Socio buscarPorCodigo(String codigo) {
        return socioRepository.findByCodigo(codigo)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el socio con código " + codigo));
    }

    public Socio crear(Socio socio) {
        // Regla de negocio: el código no se puede repetir
        if (socioRepository.findByCodigo(socio.getCodigo()).isPresent()) {
            throw new CodigoDuplicadoException(socio.getCodigo());
        }
        prepararParaGuardar(socio);
        socioRepository.save(socio);
        return socio;
    }

    /**
     * El socio llega del mapper sin id, porque el DTO no lo lleva.
     * Lo localizamos por código para recuperar su id, que es lo que usa el repositorio.
     */
    public Socio actualizar(Socio socio) {
        Socio existente = buscarPorCodigo(socio.getCodigo());
        socio.setId(existente.getId());
        prepararParaGuardar(socio);
        socioRepository.update(socio);
        return socio;
    }

    public void borrar(String codigo) {
        Socio socio = buscarPorCodigo(codigo);
        socioRepository.delete(socio.getId());
    }

    // Reglas comunes a crear y actualizar
    private void prepararParaGuardar(Socio socio) {
        socio.setNombre(socio.getNombre().trim());

        // Regla de negocio: el monitor tiene que existir
        Integer monitorId = socio.getMonitor().getId();
        Monitor monitor = monitorRepository.findById(monitorId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el monitor indicado"));
        socio.setMonitor(monitor);   // ahora lleva también el nombre
    }

    public Socio asistir(String codigo) {

        Socio socio = buscarPorCodigo(codigo);

        if (socio.getSesiones() == 0){
            throw new SinSesionesException(socio.getNombre());
        }

        socio.setSesiones(socio.getSesiones() - 1);

        socioRepository.update(socio);

        return socio;

    }
    public Socio anular(String codigo) {

        Socio socio = buscarPorCodigo(codigo);

        if (socio.getSesiones() == 20){
            throw new BonoCompletoException(socio.getNombre(), socio.getSesiones());
        }

        socio.setSesiones(socio.getSesiones() + 1);

        socioRepository.update(socio);

        return socio;

    }
}