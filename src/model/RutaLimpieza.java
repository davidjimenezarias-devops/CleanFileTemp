package model;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Enumeración que centraliza las diferentes rutas del sistema Windows
 * susceptibles de limpieza segura.
 * Permite añadir nuevas rutas en el futuro sin modificar la lógica de borrado.
 */
public enum RutaLimpieza {

    TEMP_USUARIO(
        "Temporales de Usuario (%TEMP%)",
        Paths.get(System.getProperty("java.io.tmpdir")),
        true // Marcada por defecto al abrir la aplicación
    ),
    TEMP_WINDOWS(
        "Temporales del Sistema (C:\\Windows\\Temp) [Requiere Admin]",  // 1º argumento: String descripcion
        Paths.get("C:\\Windows\\Temp"),                                             // 2º argumento: Path ruta
        false                                               // 3º argumento:boolean seleccionadoPorDefectp
    ),
    WINDOWS_UPDATE(
        "Caché Windows Update (SoftwareDistribution) [Requiere Admin]",
        Paths.get("C:\\Windows\\SoftwareDistribution\\Download"),
        false
    ),
    PREFETCH(
        "Archivos Prefetch (C:\\Windows\\Prefetch) [Requiere Admin]",
        Paths.get("C:\\Windows\\Prefetch"),
        false
    ),
    MINIATURAS_EXPLORER(
        "Caché de Miniaturas del Explorador de Windows",
        Paths.get(System.getProperty("user.home"), "AppData", "Local", "Microsoft", "Windows", "Explorer"),
        true
    );

    private final String descripcion;
    private final Path ruta;
    private final boolean seleccionadaPorDefecto;

    /**
     * Constructor del Enum.
     * @param descripcion Texto legible que verá el usuario junto al checkbox.
     * @param ruta Objeto Path moderno (NIO.2) apuntando al directorio real.
     * @param seleccionadaPorDefecto Indica si el checkbox arranca marcado.
     */
    RutaLimpieza(String descripcion, Path ruta, boolean seleccionadaPorDefecto) {
        this.descripcion = descripcion;
        this.ruta = ruta;
        this.seleccionadaPorDefecto = seleccionadaPorDefecto;
    }

    //Getters
    public String getDescripcion() { return descripcion; }
    public Path getRuta() { return ruta; }
    //En java, por convención de nombres los getters de variables booleanas empiezan por is... en lugar de get...
    public boolean isSeleccionadaPorDefecto() { return seleccionadaPorDefecto; }
}
