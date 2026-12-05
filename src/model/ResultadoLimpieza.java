package model;

/**
 * DTO inmutable que encapsula el resumen de una operación de limpieza.
 */
public class ResultadoLimpieza {
    private final int archivosEliminados;
    private final int archivosOmitidos;
    private final String detalleLog;

    public ResultadoLimpieza(int archivosEliminados, int archivosOmitidos, String detalleLog) {
        this.archivosEliminados = archivosEliminados;
        this.archivosOmitidos = archivosOmitidos;
        this.detalleLog = detalleLog;
    }

    public int getArchivosEliminados() { return archivosEliminados; }
    public int getArchivosOmitidos() { return archivosOmitidos; }
    public String getDetalleLog() { return detalleLog; }
}
