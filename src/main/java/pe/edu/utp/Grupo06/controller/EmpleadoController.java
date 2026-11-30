package pe.edu.utp.Grupo06.controller;

import jakarta.validation.Valid;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.edu.utp.Grupo06.dto.usuario.UsuarioRequestDTO;
import pe.edu.utp.Grupo06.dto.usuario.UsuarioResponseDTO;
import pe.edu.utp.Grupo06.model.Empleado;
import pe.edu.utp.Grupo06.service.IEmpleadoService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/empleados")
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class EmpleadoController {

    private final IEmpleadoService empleadoService;

    public EmpleadoController(IEmpleadoService empleadoService) {
        this.empleadoService = empleadoService;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {
        List<UsuarioResponseDTO> empleados = empleadoService.listarTodos()
                .stream()
                .map(this::mapearADTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(empleados);
    }

    @GetMapping("/activos")
    public ResponseEntity<List<UsuarioResponseDTO>> listarActivos() {
        List<UsuarioResponseDTO> empleados = empleadoService.listarActivos()
                .stream()
                .map(this::mapearADTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(empleados);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(mapearADTO(empleadoService.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> registrar(@Valid @RequestBody UsuarioRequestDTO request) {
        Empleado e = new Empleado();
        e.setUsername(request.getUsername());
        e.setPassword(request.getPassword());
        e.setNombreCompleto(request.getNombreCompletoNormalizado());
        e.setEmail(request.getEmail() != null ? request.getEmail().trim() : null);
        e.setTelefono(request.getTelefonoNormalizado());
        e.setRol(request.getRol());
        e.setActivo(true);

        try {
            Empleado guardado = empleadoService.registrar(e);
            return ResponseEntity.status(HttpStatus.CREATED).body(mapearADTO(guardado));
        } catch (IllegalArgumentException | IllegalStateException | pe.edu.utp.Grupo06.exception.ValidacionException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException(ex.getMessage(), ex);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> actualizar(@PathVariable Long id,
                                                         @Valid @RequestBody UsuarioRequestDTO request) {
        Empleado e = new Empleado();
        e.setUsername(request.getUsername());
        e.setNombreCompleto(request.getNombreCompletoNormalizado());
        e.setEmail(request.getEmail() != null ? request.getEmail().trim() : null);
        e.setTelefono(request.getTelefonoNormalizado());
        e.setPassword(request.getPassword());
        e.setRol(request.getRol());

        try {
            Empleado actualizado = empleadoService.actualizar(id, e);
            return ResponseEntity.ok(mapearADTO(actualizado));
        } catch (IllegalArgumentException | IllegalStateException | pe.edu.utp.Grupo06.exception.ValidacionException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException(ex.getMessage(), ex);
        }
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<Void> cambiarEstado(@PathVariable Long id,
                                              @RequestParam Boolean activo,
                                              Authentication authentication) {
        Long actorId = Long.parseLong(authentication.getName());
        if (actorId.equals(id) && Boolean.FALSE.equals(activo)) {
            throw new IllegalArgumentException("No puedes desactivar tu propia cuenta mientras estás en sesión.");
        }
        try {
            empleadoService.cambiarEstado(id, activo);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException | IllegalStateException | pe.edu.utp.Grupo06.exception.ValidacionException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException(ex.getMessage(), ex);
        }
    }

    private UsuarioResponseDTO mapearADTO(Empleado e) {
        return new UsuarioResponseDTO(
                e.getId(),
                e.getUsername(),
                e.getNombreCompleto(),
                e.getEmail(),
                e.getTelefono(),
                e.getActivo(),
                e.getRol()
        );
    }
}
