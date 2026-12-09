package es.daw.gimnasiojdbc.controller;

import es.daw.gimnasiojdbc.dto.MonitorDto;
import es.daw.gimnasiojdbc.mapper.MonitorMapper;
import es.daw.gimnasiojdbc.model.Monitor;
import es.daw.gimnasiojdbc.service.MonitorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/monitores")
@RequiredArgsConstructor
public class MonitorController {

    private final MonitorService monitorService;
    private final MonitorMapper monitorMapper;

    @GetMapping
    public String listar(Model model) {
        List<MonitorDto> monitores = monitorService.listar().stream()
                .map(monitorMapper::toDto)
                .toList();
        model.addAttribute("monitores", monitores);
        return "monitores/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("monitorDto", new MonitorDto());
        return "monitores/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Monitor monitor = monitorService.buscarPorId(id);   // 404 si no existe
        model.addAttribute("monitorDto", monitorMapper.toDto(monitor));
        return "monitores/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute MonitorDto monitorDto,
                          BindingResult result,
                          RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "monitores/formulario";
        }

        Monitor monitor = monitorMapper.toModelEntity(monitorDto);

        if (monitorDto.getId() == null) {
            Monitor creado = monitorService.crear(monitor);
            redirectAttributes.addFlashAttribute("mensaje",
                    "Monitor " + creado.getNombre() + " creado");
        } else {
            Monitor actualizado = monitorService.actualizar(monitor);
            redirectAttributes.addFlashAttribute("mensaje",
                    "Monitor " + actualizado.getNombre() + " actualizado");
        }

        return "redirect:/monitores";
    }

    @PostMapping("/borrar/{id}")
    public String borrar(@PathVariable Integer id,
                         RedirectAttributes redirectAttributes) {
        String nombre = monitorService.buscarPorId(id).getNombre();
        int numSocios = monitorService.borrar(id);

        String socios = numSocios == 1 ? "1 socio" : numSocios + " socios";
        redirectAttributes.addFlashAttribute("mensaje",
                "Monitor " + nombre + " borrado junto con " + socios);

        return "redirect:/monitores";
    }
}