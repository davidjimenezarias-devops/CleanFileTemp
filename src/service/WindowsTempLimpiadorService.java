package service;

import model.ResultadoLimpieza;
import model.RutaLimpieza;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;

/**
 * Implementación concreta para Windows utilizando la API moderna NIO.2 (java.nio.file).
 * Recorre de forma segura cada directorio seleccionado eliminando archivos y subcarpetas,
 * gestionando adecuadamente los bloqueos del sistema y la falta de permisos de Administrador.
 */
public class WindowsTempLimpiadorService implements ILimpiadorService {

    @Override
    public ResultadoLimpieza ejecutarLimpieza(List<RutaLimpieza> rutasSeleccionadas) {
        // Usamos arrays de 1 elemento porque Java exige que las variables modificadas
        // dentro de una clase interna (SimpleFileVisitor) sean efectivamente finales.
        final int[] eliminados = {0};
        final int[] omitidos = {0};
        StringBuilder log = new StringBuilder();

        for (RutaLimpieza objetivo : rutasSeleccionadas) {
            Path directorioRaiz = objetivo.getRuta();
            log.append(">>> ANALIZANDO: ").append(objetivo.getDescripcion()).append("\n");
            log.append("    Ruta: ").append(directorioRaiz.toAbsolutePath()).append("\n");

            // 1. Verificamos que la ruta exista en el equipo antes de intentar recorrerla
            if (!Files.exists(directorioRaiz) || !Files.isDirectory(directorioRaiz)) {
                log.append("    [OMITIDO] El directorio no existe en este equipo.\n\n");
                continue;
            }

            // 2. Comprobamos si el usuario actual tiene permisos de lectura sobre la carpeta
            if (!Files.isReadable(directorioRaiz)) {
                log.append("    [SIN PERMISOS] Ejecuta el programa como Administrador para acceder aquí.\n\n");
                continue;
            }

            try {
                // walkFileTree recorre todo el árbol de subcarpetas de abajo hacia arriba
                Files.walkFileTree(directorioRaiz, new SimpleFileVisitor<Path>() {

                    @Override
                    public FileVisitResult visitFile(Path archivo, BasicFileAttributes attrs) {
                        try {
                            Files.delete(archivo);
                            eliminados[0]++;
                            log.append("    [OK] Archivo borrado: ").append(archivo.getFileName()).append("\n");
                        } catch (AccessDeniedException e) {
                            // Windows deniega el borrado por falta de privilegios de Administrador
                            omitidos[0]++;
                            log.append("    [SIN PERMISOS] Requiere Admin: ").append(archivo.getFileName()).append("\n");
                        } catch (IOException e) {
                            // Archivo bloqueado porque un programa abierto lo está usando ahora mismo
                            omitidos[0]++;
                        }
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult visitFileFailed(Path archivo, IOException exc) {
                        // Si una subcarpeta interna tiene acceso denegado, la saltamos sin detener el proceso
                        if (exc instanceof AccessDeniedException) {
                            log.append("    [SIN PERMISOS] Subcarpeta protegida: ").append(archivo.getFileName()).append("\n");
                        }
                        omitidos[0]++;
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult postVisitDirectory(Path dir, IOException exc) {
                        // Una vez vaciada una subcarpeta, la borramos (protegiendo siempre la carpeta raíz)
                        if (!dir.equals(directorioRaiz)) {
                            try {
                                Files.delete(dir);
                                eliminados[0]++;
                            } catch (IOException e) {
                                omitidos[0]++;
                            }
                        }
                        return FileVisitResult.CONTINUE;
                    }
                });

            } catch (AccessDeniedException e) {
                log.append("    [SIN PERMISOS] Acceso denegado. Ejecuta la aplicación como Administrador.\n");
            } catch (IOException e) {
                log.append("    [ERROR] Fallo inesperado al recorrer el directorio: ").append(e.getMessage()).append("\n");
            }

            log.append("\n");
        }

        return new ResultadoLimpieza(eliminados[0], omitidos[0], log.toString());
    }
}

