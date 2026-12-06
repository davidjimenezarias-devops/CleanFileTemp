package service;

import model.ResultadoLimpieza;
import model.RutaLimpieza;
import java.util.List;

/**
 * Contrato que define las operaciones de limpieza del sistema y verificación de privilegios.
 */
public interface ILimpiadorService {

    /**
     * Ejecuta la limpieza sobre todas las rutas marcadas por el usuario.
     */
    ResultadoLimpieza ejecutarLimpieza(List<RutaLimpieza> rutasSeleccionadas);

    /**
     * Comprueba si la aplicación se está ejecutando con privilegios de Administrador.
     */
    boolean esAdministrador();
}

