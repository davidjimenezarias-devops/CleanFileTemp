package service;

import model.ResultadoLimpieza;

/**
 * Contrato que define las operaciones de cualquier servicio de limpieza del sistema.
 */
public interface LimpiadorService {
    ResultadoLimpieza ejecutarLimpieza();
    String obtenerRutaObjetivo();
}
