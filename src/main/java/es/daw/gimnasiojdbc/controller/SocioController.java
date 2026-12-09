package es.daw.gimnasiojdbc.controller;

import es.daw.gimnasiojdbc.dto.MonitorDto;
import es.daw.gimnasiojdbc.dto.FiltroSociosDto;
import es.daw.gimnasiojdbc.dto.SocioDto;
import es.daw.gimnasiojdbc.exception.BonoCompletoException;
import es.daw.gimnasiojdbc.exception.CodigoDuplicadoException;
import es.daw.gimnasiojdbc.exception.SinSesionesException;
import es.daw.gimnasiojdbc.mapper.MonitorMapper;
import es.daw.gimnasiojdbc.mapper.SocioMapper;
import es.daw.gimnasiojdbc.model.Socio;
import es.daw.gimnasiojdbc.service.MonitorService;
import es.daw.gimnasiojdbc.service.SocioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/socios")
@RequiredArgsConstructor
public class SocioController {

    private final SocioService socioService;
    private final MonitorService monitorService;
    private final SocioMapper socioMapper;
    private final MonitorMapper monitorMapper;

    /** Disponible en todas las vistas de este controlador, también al volver con errores. */
    @ModelAttribute("monitores")
    public List<MonitorDto> monitores() {
        return monitorService.listar().stream()
                .map(monitorMapper::toDto)
                .toList();
    }

    // READ: listado con filtros opcionales
    @GetMapping
    public String listar(@Valid @ModelAttribute("filtro") FiltroSociosDto filtro,
                         BindingResult result,
                         Model model) {

        Integer desde = filtro.getAnioDesde();
        Integer hasta = filtro.getAnioHasta();
        if (desde != null && hasta != null && hasta < desde) {
            result.rejectValue("anioHasta", "filtro.rango.invalido");
        }

        // Con errores no se añade "socios": la vista no muestra la tabla
        if (!result.hasErrors()) {
            List<SocioDto> socios = socioService.buscar(filtro.getMonitorId(), desde, hasta, filtro.getNombre(), filtro.getLimite(), filtro.getOrden(), filtro.isVeteranos(), filtro.isConSesiones()).stream()
                    .map(socioMapper::toDto)
                    .toList();
            model.addAttribute("socios", socios);
        }

        return "socios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("socioDto", new SocioDto());
        return "socios/formulario";
    }

    @GetMapping("/editar/{codigo}")
    public String editar(@PathVariable String codigo, Model model) {
        Socio socio = socioService.buscarPorCodigo(codigo);   // 404 si no existe
        model.addAttribute("socioDto", socioMapper.toDto(socio));
        return "socios/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute SocioDto socioDto,
                          BindingResult result,
                          RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "socios/formulario";
        }

        Socio socio = socioMapper.toModelEntity(socioDto);

        if (socioDto.isEdicion()) {
            Socio actualizado = socioService.actualizar(socio);
            redirectAttributes.addFlashAttribute("mensaje",
                    "Socio " + actualizado.getNombre() + " actualizado");
        } else {
            try {
                Socio creado = socioService.crear(socio);
                redirectAttributes.addFlashAttribute("mensaje",
                        "Socio " + creado.getNombre() + " creado");
            } catch (CodigoDuplicadoException e) {
                // Regla de negocio: se muestra junto al campo, sin perder los datos
                result.rejectValue("codigo", "socio.codigo.duplicado");
                return "socios/formulario";
            }
        }

        return "redirect:/socios";
    }

    @PostMapping("/borrar/{codigo}")
    public String borrar(@PathVariable String codigo,
                         RedirectAttributes redirectAttributes) {
        socioService.borrar(codigo);
        redirectAttributes.addFlashAttribute("mensaje", "Socio con código " + codigo + " borrado");
        return "redirect:/socios";
    }

    @PostMapping("/asistir/{codigo}")
    public String asistir(@PathVariable String codigo,
                         RedirectAttributes redirectAttributes) {

        try {
            Socio socio = socioService.asistir(codigo);
            redirectAttributes.addFlashAttribute("mensaje", "Asistencia de " + socio.getNombre() + " registrada. Le quedan " + socio.getSesiones() + " sesiones");
        }catch (SinSesionesException e){
            redirectAttributes.addFlashAttribute("error",e.getMessage());
        }
        return "redirect:/socios";
    }
    @PostMapping("/anular/{codigo}")
    public String anular(@PathVariable String codigo,
                          RedirectAttributes redirectAttributes) {
        try {
            Socio socio = socioService.anular(codigo);
            redirectAttributes.addFlashAttribute("mensaje", "Anulada una asistencia de " + socio.getNombre() + ". Ahora tiene " + socio.getSesiones() + " sesiones");
        }catch (BonoCompletoException e){
            redirectAttributes.addFlashAttribute("error",e.getMessage());
        }
        return "redirect:/socios";
    }
}