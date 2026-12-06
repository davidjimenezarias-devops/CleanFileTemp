import service.ILimpiadorService;
import service.WindowsTempLimpiadorService;
import ui.VentanaPrincipal;
import java.awt.Color;

import javax.swing.*;

/**
 * Clase principal (Composition Root) encargada de configurar el tema visual moderno (Nimbus),
 * instanciar dependencias y arrancar la aplicación en el hilo de eventos de Swing (EDT).
 */
public class App {
    public static void main(String[] args) {
        // Activamos el estilo visual moderno Nimbus incluido en el JDK
        try {

            // Personalizamos los colores base de Nimbus antes de activarlo
            UIManager.put("control", new Color(185, 190, 198));    // Gris medio para fondos y paneles
            UIManager.put("nimbusBase", new Color(70, 80, 95));    // Gris pizarra oscuro para botones y barras

            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Si falla, mantiene el tema por defecto del sistema operativo
        }

        SwingUtilities.invokeLater(() -> {
            ILimpiadorService servicio = new WindowsTempLimpiadorService();
            VentanaPrincipal ventana = new VentanaPrincipal(servicio);
            ventana.setVisible(true);
        });
    }
}

