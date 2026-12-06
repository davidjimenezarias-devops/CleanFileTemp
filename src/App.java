import service.ILimpiadorService;
import service.WindowsTempLimpiadorService;
import ui.VentanaPrincipal;

import javax.swing.SwingUtilities;

/**
 * Clase principal (Composition Root) encargada de instanciar las dependencias
 * concretas, inyectarlas en la interfaz gráfica y arrancar la aplicación
 * de forma segura dentro del hilo de eventos de Swing (EDT).
 */
public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // 1. Instanciamos la implementación concreta del servicio para Windows
            ILimpiadorService servicio = new WindowsTempLimpiadorService();
            
            // 2. Inyectamos el servicio en la ventana principal
            VentanaPrincipal ventana = new VentanaPrincipal(servicio);
            
            // 3. Hacemos visible la interfaz gráfica
            ventana.setVisible(true);
        });
    }
}
