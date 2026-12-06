package model;

/**
 * DTO inmutable que encapsula las métricas completas de una operación de limpieza:
 * archivos eliminados, archivos omitidos, espacio total recuperado en bytes y log.
 */
public class ResultadoLimpieza {
    private final int archivosEliminados;
    private final int archivosOmitidos;
    private final long bytesLiberados;
    private final String detalleLog;

    public ResultadoLimpieza(int archivosEliminados, int archivosOmitidos, long bytesLiberados, String detalleLog) {
        this.archivosEliminados = archivosEliminados;
        this.archivosOmitidos = archivosOmitidos;
        this.bytesLiberados = bytesLiberados;
        this.detalleLog = detalleLog;
    }

    public int getArchivosEliminados() { return archivosEliminados; }
    public int getArchivosOmitidos() { return archivosOmitidos; }
    public long getBytesLiberados() { return bytesLiberados; }
    public String getDetalleLog() { return detalleLog; }

    /**
     * Convierte los bytes liberados a una cadena legible (B, KB, MB o GB).
     * Ejemplo: 15728640 bytes -> "15,00 MB"
     */
    public String getEspacioFormateado() {
        if (bytesLiberados < 1024) {
            return bytesLiberados + " B";
        }
        double kb = bytesLiberados / 1024.0;
        if (kb < 1024) {
            return String.format("%.2f KB", kb);
        }
        double mb = kb / 1024.0;
        if (mb < 1024) {
            return String.format("%.2f MB", mb);
        }
        double gb = mb / 1024.0;
        return String.format("%.2f GB", gb);
    }
}
