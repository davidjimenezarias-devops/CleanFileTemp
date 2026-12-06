package ui;

import model.ResultadoLimpieza;
import model.RutaLimpieza;
import service.ILimpiadorService;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Interfaz gráfica principal (Vista + Controlador de eventos).
 * Construye dinámicamente los selectores a partir del Enum RutaLimpieza
 * y carga el icono corporativo desde /resources/CleanFileTemp.png.
 */
public class VentanaPrincipal extends JFrame {

    /*declara una referencia de tipo interfaz para recibir por constructor cualquier clase
    /que cumpla ese contrato*/
    private final ILimpiadorService limpiadorService;
    
    // Mapa que vincula cada Checkbox visual con su objeto Enum RutaLimpieza correspondiente
    private final Map<JCheckBox, RutaLimpieza> mapaCheckboxes = new HashMap<>();
    
    private JTextArea areaLog;
    private JButton btnLimpiar;

    public VentanaPrincipal(ILimpiadorService limpiadorService) {
        this.limpiadorService = limpiadorService;
        configurarVentana();
        cargarIconoVentana();
        inicializarComponentes();
    }

    /**
     * Configura las propiedades básicas de la ventana principal (tamaño, cierre, centrado).
     */
    private void configurarVentana() {
        setTitle("CleanFileTemp v2.0 - Limpiador Modular");
        setSize(680, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centra la ventana en la pantalla
        setLayout(new BorderLayout(10, 10));
    }

    /**
     * Carga el icono 256x256 desde la carpeta interna /resources/CleanFileTemp.png.
     */
    private void cargarIconoVentana() {
        URL urlIcono = getClass().getResource("/resources/CleanFileTemp.png");
        if (urlIcono != null) {
            ImageIcon icono = new ImageIcon(urlIcono);
            setIconImage(icono.getImage());
        } else {
            System.err.println("[AVISO] No se encontró /resources/CleanFileTemp.png en el classpath.");
        }
    }

    /**
     * Crea y distribuye los paneles visuales:
     * - NORTH: Panel con las casillas de verificación (JCheckBox).
     * - CENTER: Consola de resultados con barra de desplazamiento (JScrollPane).
     * - SOUTH: Botón de ejecución.
     */
    private void inicializarComponentes() {
        // 1. Panel superior de selección de rutas (BoxLayout apila elementos verticalmente)
        JPanel panelOpciones = new JPanel();
        panelOpciones.setLayout(new BoxLayout(panelOpciones, BoxLayout.Y_AXIS));
        panelOpciones.setBorder(BorderFactory.createTitledBorder("Selecciona las ubicaciones a limpiar:"));

        // Recorremos todos los valores del Enum para crear su checkbox automáticamente
        for (RutaLimpieza ruta : RutaLimpieza.values()) {
            JCheckBox checkBox = new JCheckBox(ruta.getDescripcion(), ruta.isSeleccionadaPorDefecto());
            checkBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
            mapaCheckboxes.put(checkBox, ruta);
            panelOpciones.add(checkBox);
        }

        add(panelOpciones, BorderLayout.NORTH);

        // 2. Área central de registro (Log)
        areaLog = new JTextArea();
        areaLog.setEditable(false);
        areaLog.setFont(new Font("Consolas", Font.PLAIN, 12));
        areaLog.setMargin(new Insets(8, 8, 8, 8));
        add(new JScrollPane(areaLog), BorderLayout.CENTER);

        // 3. Botón inferior de acción
        btnLimpiar = new JButton("Iniciar Limpieza Seleccionada");
        btnLimpiar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnLimpiar.setPreferredSize(new Dimension(0, 40));
        btnLimpiar.addActionListener(e -> validarYEjecutarLimpieza());
        add(btnLimpiar, BorderLayout.SOUTH);
    }

    /**
     * Recoge qué casillas ha marcado el usuario y valida que haya al menos una seleccionada.
     */
    private void validarYEjecutarLimpieza() {
        List<RutaLimpieza> seleccionadas = new ArrayList<>();

        for (Map.Entry<JCheckBox, RutaLimpieza> entrada : mapaCheckboxes.entrySet()) {
            if (entrada.getKey().isSelected()) {
                seleccionadas.add(entrada.getValue());
            }
        }

        if (seleccionadas.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Por favor, marca al menos una carpeta para limpiar.",
                "Sin selección",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        iniciarProcesoAsincrono(seleccionadas);
    }

    /**
     * Lanza la limpieza en un hilo en segundo plano (SwingWorker) para no congelar la interfaz.
     */
    private void iniciarProcesoAsincrono(List<RutaLimpieza> rutasSeleccionadas) {
        btnLimpiar.setEnabled(false);
        areaLog.setText("Iniciando proceso de limpieza...\n\n");

        SwingWorker<ResultadoLimpieza, Void> worker = new SwingWorker<>() {
            @Override
            protected ResultadoLimpieza doInBackground() {
                return limpiadorService.ejecutarLimpieza(rutasSeleccionadas);
            }

            @Override
            protected void done() {
                try {
                    ResultadoLimpieza resultado = get();
                    areaLog.append(resultado.getDetalleLog());
                    areaLog.append("==================================================\n");
                    areaLog.append("RESUMEN FINAL DE LIMPIEZA:\n");
                    areaLog.append(" - Total elementos eliminados: " + resultado.getArchivosEliminados() + "\n");
                    areaLog.append(" - Total omitidos (en uso / sin permisos): " + resultado.getArchivosOmitidos() + "\n");
                } catch (Exception ex) {
                    areaLog.append("[ERROR CRÍTICO] " + ex.getMessage());
                } finally {
                    btnLimpiar.setEnabled(true);
                }
            }
        };

        worker.execute();
    }
}

