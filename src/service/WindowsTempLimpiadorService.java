package service;

import model.ResultadoLimpieza;
import java.io.File;

/**
 * Implementación específica para limpiar el directorio temporal del usuario en Windows.
 */
public class WindowsTempLimpiadorService implements LimpiadorService {

    private final File directorioTemp;

    public WindowsTempLimpiadorService() {
        String rutaSistema = System.getProperty("java.io.tmpdir");
        this.directorioTemp = new File(rutaSistema);
    }

    @Override
    public String obtenerRutaObjetivo() {
        return directorioTemp.getAbsolutePath();
    }

    @Override
    public ResultadoLimpieza ejecutarLimpieza() {
        int eliminados = 0;
        int omitidos = 0;
        StringBuilder log = new StringBuilder();

        File[] elementos = directorioTemp.listFiles();
        
        if (elementos == null) {
            log.append("[AVISO] No se pudo acceder al directorio o está vacío.\n");
            return new ResultadoLimpieza(0, 0, log.toString());
        }

        for (File elemento : elementos) {
            if (eliminarRecursivamente(elemento)) {
                eliminados++;
                log.append("[OK] Eliminado: ").append(elemento.getName()).append("\n");
            } else {
                omitidos++;
            }
        }

        return new ResultadoLimpieza(eliminados, omitidos, log.toString());
    }

    private boolean eliminarRecursivamente(File archivo) {
        if (archivo.isDirectory()) {
            File[] hijos = archivo.listFiles();
            if (hijos != null) {
                for (File hijo : hijos) {
                    eliminarRecursivamente(hijo);
                }
            }
        }
        return archivo.delete();
    }
}
