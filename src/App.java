import service.LimpiadorService;
import service.WindowsTempLimpiadorService;
import ui.VentanaPrincipal;

import javax.swing.SwingUtilities;

/**
 * Clase principal encargada de instanciar dependencias y arrancar la aplicación.
 */
public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LimpiadorService servicio = new WindowsTempLimpiadorService();
            VentanaPrincipal ventana = new VentanaPrincipal(servicio);
            ventana.setVisible(true);
        });
    }
}
