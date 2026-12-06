package service;

import model.ResultadoLimpieza;
import model.RutaLimpieza;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;

/**
 * Implementación concreta para Windows utilizando la API moderna NIO.2 (java.nio.file).
 * Calcula el espacio real liberado en bytes y detecta privilegios de Administrador.
 */
public class WindowsTempLimpiadorService implements ILimpiadorService {

    @Override
    public boolean esAdministrador() {
        // Comprobación segura en Windows: solo un Administrador puede listar C:\Windows\System32\config
        File carpetaProtegida = new File("C:\\Windows\\System32\\config");
        return carpetaProtegida.exists() && carpetaProtegida.list() != null;
    }

    @Override
    public ResultadoLimpieza ejecutarLimpieza(List<RutaLimpieza> rutasSeleccionadas) {
        final int[] eliminados = {0};
        final int[] omitidos = {0};
        final long[] bytesLiberados = {0L};
        StringBuilder log = new StringBuilder();

        for (RutaLimpieza objetivo : rutasSeleccionadas) {
            Path directorioRaiz = objetivo.getRuta();
            log.append(">>> ANALIZANDO: ").append(objetivo.getDescripcion()).append("\n");
            log.append("    Ruta: ").append(directorioRaiz.toAbsolutePath()).append("\n");

            if (!Files.exists(directorioRaiz) || !Files.isDirectory(directorioRaiz)) {
                log.append("    [OMITIDO] El directorio no existe en este equipo.\n\n");
                continue;
            }

            if (!Files.isReadable(directorioRaiz)) {
                log.append("    [SIN PERMISOS] Ejecuta el programa como Administrador para acceder aquí.\n\n");
                continue;
            }

            try {
                Files.walkFileTree(directorioRaiz, new SimpleFileVisitor<Path>() {

                    @Override
                    public FileVisitResult visitFile(Path archivo, BasicFileAttributes attrs) {
                        // Guardamos el tamaño en bytes ANTES de borrarlo (una vez borrado ya no existe)
                        long tamanoArchivo = attrs.size();
                        try {
                            Files.delete(archivo);
                            eliminados[0]++;
                            bytesLiberados[0] += tamanoArchivo;
                            log.append("    [OK] Archivo borrado: ").append(archivo.getFileName()).append("\n");
                        } catch (AccessDeniedException e) {
                            omitidos[0]++;
                            log.append("    [SIN PERMISOS] Requiere Admin: ").append(archivo.getFileName()).append("\n");
                        } catch (IOException e) {
                            omitidos[0]++;
                        }
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult visitFileFailed(Path archivo, IOException exc) {
                        if (exc instanceof AccessDeniedException) {
                            log.append("    [SIN PERMISOS] Subcarpeta protegida: ").append(archivo.getFileName()).append("\n");
                        }
                        omitidos[0]++;
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult postVisitDirectory(Path dir, IOException exc) {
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
                log.append("    [SIN PERMISOS] Acceso denegado. Ejecuta como Administrador.\n");
            } catch (IOException e) {
                log.append("    [ERROR] Fallo inesperado: ").append(e.getMessage()).append("\n");
            }

            log.append("\n");
        }

        return new ResultadoLimpieza(eliminados[0], omitidos[0], bytesLiberados[0], log.toString());
    }
}


