package com.isil.edu.pe.spedidos.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

import com.isil.edu.pe.spedidos.exception.RevisionInvalidaException;
import com.isil.edu.pe.spedidos.repository.PedidoRevisionJdbcRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * PA4: validaciones del servicio de revisión aisladas con Mockito.
 */
@ExtendWith(MockitoExtension.class)
class PedidoRevisionServiceImplTest {

  @Mock
  private PedidoRevisionJdbcRepository revisionRepository;

  @InjectMocks
  private PedidoRevisionServiceImpl revisionService;

  @ParameterizedTest
  @ValueSource(longs = {0L, -1L, -50L})
  @DisplayName("Validación: un pedidoId menor o igual a cero no llega al repositorio")
  void rechazaIdInvalidoAntesDeEscribir(long pedidoId) {
    // Ejecutar (Act)
    RevisionInvalidaException error = assertThrows(RevisionInvalidaException.class,
        () -> revisionService.revisar(pedidoId, "Observación válida"));

    // Verificar (Assert)
    assertEquals("El ID del pedido debe ser mayor que cero.", error.getMessage());
    verifyNoInteractions(revisionRepository);
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   "})
  @DisplayName("Validación: una observación vacía no llega al repositorio")
  void rechazaObservacionVaciaAntesDeEscribir(String observacion) {
    // Ejecutar (Act)
    RevisionInvalidaException error = assertThrows(RevisionInvalidaException.class,
        () -> revisionService.revisar(5L, observacion));

    // Verificar (Assert)
    assertEquals("La observación de la revisión es obligatoria.", error.getMessage());
    verifyNoInteractions(revisionRepository);
  }

  @Test
  @DisplayName("Validación: una observación de más de 250 caracteres se rechaza")
  void rechazaObservacionDemasiadoLarga() {
    // Preparar (Arrange)
    String observacion = "x".repeat(PedidoRevisionServiceImpl.MAX_OBSERVACION + 1);

    // Ejecutar y verificar (Act + Assert)
    assertThrows(RevisionInvalidaException.class, () -> revisionService.revisar(5L, observacion));
    verifyNoInteractions(revisionRepository);
  }
}
