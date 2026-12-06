package service;

import model.*;
import java.util.List;

/**
 * Contrato que define las operaciones de cualquier servicio de limpieza del sistema.
 * Desacopla la interfaz gráfica de la implementación concreta del sistema operativo
 */
public interface ILimpiadorService {

    /**
     * Ejecuta la limpieza sobre todas las rutas marcadas por el usuario.
     *
     * @param rutasSeleccionadas Lista de enumerados RutaLimpieza seleccionados en la UI.
     * @return Objeto DTO con el conteo total de archivos borrados, omitidos y el registro detallado.
     */
    ResultadoLimpieza ejecutarLimpieza(List<RutaLimpieza> rutasSeleccionadas);
}
