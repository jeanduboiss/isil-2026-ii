package com.isil.edu.pe.spedidos.controller;

import com.isil.edu.pe.spedidos.client.reportes.PedidoReporteClient;
import com.isil.edu.pe.spedidos.client.reportes.PedidoReporteNoDisponibleException;
import com.isil.edu.pe.spedidos.client.reportes.PedidoReporteSolicitudException;
import com.isil.edu.pe.spedidos.exception.PedidoNoEncontradoException;
import com.isil.edu.pe.spedidos.exception.PedidoYaRevisadoException;
import com.isil.edu.pe.spedidos.exception.RevisionInvalidaException;
import com.isil.edu.pe.spedidos.repository.model.PedidoRevision;
import com.isil.edu.pe.spedidos.service.PedidoRevisionService;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * PA4: pantalla de supervisión y revisión de pedidos.
 *
 * <pre>
 * GET  /supervision/pedidos              -> PedidoReporteClient -> pedidos-reportes-service
 * POST /supervision/pedidos/{id}/revisar -> PedidoRevisionService -> Repository JDBC -> MySQL
 * </pre>
 *
 * <p>El controlador no ejecuta SQL: recibe parámetros, delega y arma el Model.
 * Si la revisión es correcta aplica Post/Redirect/Get; si falla, vuelve a
 * mostrar la vista con el código HTTP que corresponde (400, 404 o 409).</p>
 */
@Controller
@RequestMapping("/supervision/pedidos")
public class SupervisionPedidoController {

  private static final Logger log = LoggerFactory.getLogger(SupervisionPedidoController.class);
  private static final String VISTA = "supervision-pedidos";

  private final PedidoRevisionService revisionService;
  private final PedidoReporteClient reporteClient;

  public SupervisionPedidoController(PedidoRevisionService revisionService,
      PedidoReporteClient reporteClient) {
    this.revisionService = revisionService;
    this.reporteClient = reporteClient;
  }

  @GetMapping
  public String ver(@RequestParam(name = "estado", defaultValue = "") String estado,
      Model model, Authentication authentication, HttpServletResponse response) {
    cargarVista(model, estado, authentication, response);
    return VISTA;
  }

  @PostMapping("/{id}/revisar")
  public String revisar(@PathVariable("id") String id,
      @RequestParam(name = "observacion", defaultValue = "") String observacion,
      Model model, Authentication authentication, HttpServletResponse response,
      RedirectAttributes redirectAttributes) {
    try {
      long pedidoId = convertirId(id);
      PedidoRevision revision = revisionService.revisar(pedidoId, observacion);

      // PRG: POST correcto -> redirect -> GET /supervision/pedidos
      redirectAttributes.addFlashAttribute("exito",
          "Pedido " + pedidoId + " revisado correctamente (revisión N.° " + revision.id() + ").");
      redirectAttributes.addAttribute("revisado", pedidoId);
      return "redirect:/supervision/pedidos";
    } catch (RevisionInvalidaException e) {
      return mostrarError(model, authentication, response, HttpStatus.BAD_REQUEST, e.getMessage());
    } catch (PedidoNoEncontradoException e) {
      return mostrarError(model, authentication, response, HttpStatus.NOT_FOUND, e.getMessage());
    } catch (PedidoYaRevisadoException e) {
      return mostrarError(model, authentication, response, HttpStatus.CONFLICT, e.getMessage());
    } catch (DataAccessException e) {
      log.error("Fallo de base de datos al revisar el pedido {}", id, e);
      return mostrarError(model, authentication, response, HttpStatus.INTERNAL_SERVER_ERROR,
          "No se pudo registrar la revisión. La operación se revirtió y no se guardaron cambios.");
    }
  }

  private long convertirId(String id) {
    try {
      return Long.parseLong(id.trim());
    } catch (NumberFormatException e) {
      throw new RevisionInvalidaException("El ID del pedido debe ser un número mayor que cero.");
    }
  }

  private String mostrarError(Model model, Authentication authentication,
      HttpServletResponse response, HttpStatus status, String mensaje) {
    response.setStatus(status.value());
    model.addAttribute("error", mensaje);
    cargarVista(model, "", authentication, response);
    return VISTA;
  }

  /**
   * Arma el Model con los datos que entrega pedidos-reportes-service.
   * Si el servicio no responde, la página se muestra igual con un aviso.
   */
  private void cargarVista(Model model, String estado, Authentication authentication,
      HttpServletResponse response) {
    String filtro = estado == null ? "" : estado.trim().toUpperCase();
    model.addAttribute("estado", filtro);
    model.addAttribute("puedeRevisar", esOperador(authentication));
    try {
      model.addAttribute("estadisticas", reporteClient.obtenerEstadisticasRevision());
      model.addAttribute("pedidos", reporteClient.listarRevisiones(filtro));
      model.addAttribute("servicioDisponible", true);
    } catch (PedidoReporteNoDisponibleException e) {
      if (response.getStatus() == HttpStatus.OK.value()) {
        response.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
      }
      model.addAttribute("pedidos", List.of());
      model.addAttribute("servicioDisponible", false);
      model.addAttribute("avisoServicio", e.getMessage());
    } catch (PedidoReporteSolicitudException e) {
      if (response.getStatus() == HttpStatus.OK.value()) {
        response.setStatus(HttpStatus.BAD_REQUEST.value());
      }
      model.addAttribute("pedidos", List.of());
      model.addAttribute("servicioDisponible", true);
      model.addAttribute("error", "El estado debe ser PENDIENTE o REVISADO.");
    }
  }

  private boolean esOperador(Authentication authentication) {
    return authentication != null && authentication.getAuthorities().stream()
        .anyMatch(a -> "ROLE_OPERADOR".equals(a.getAuthority()));
  }
}
