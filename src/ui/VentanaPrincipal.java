package ui;

import model.ResultadoLimpieza;
import model.RutaLimpieza;
import service.ILimpiadorService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Interfaz gráfica v3.0 con diseño moderno en tonos gris pizarra medio,
 * indicador de privilegios de Administrador, selección rápida y espacio liberado.
 */
public class VentanaPrincipal extends JFrame {

    // Color gris medio centralizado: baja los números para hacerlo más oscuro o súbelos para aclararlo
    private static final Color COLOR_FONDO = new Color(185, 192, 200);
    private static final Color COLOR_PANEL_OPCIONES = new Color(198, 204, 212);

    private final ILimpiadorService limpiadorService;
    private final Map<JCheckBox, RutaLimpieza> mapaCheckboxes = new HashMap<>();

    private JTextArea areaLog;
    private JButton btnLimpiar;
    private JProgressBar barraProgreso;
    private JLabel lblResumenRapido;

    public VentanaPrincipal(ILimpiadorService limpiadorService) {
        this.limpiadorService = limpiadorService;
        configurarVentana();
        cargarIconoVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("CleanFileTemp v3.0 - Optimizador de Sistema");
        setSize(720, 580);
        setMinimumSize(new Dimension(600, 480));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelRaiz = (JPanel) getContentPane();
        panelRaiz.setBorder(new EmptyBorder(10, 12, 12, 12));
        panelRaiz.setBackground(COLOR_FONDO);
    }

    private void cargarIconoVentana() {
        URL urlIcono = getClass().getResource("/resources/CleanFileTemp.png");
        if (urlIcono != null) {
            setIconImage(new ImageIcon(urlIcono).getImage());
        }
    }

    private void inicializarComponentes() {
        // --- PANEL NORTE ---
        JPanel panelNorte = new JPanel();
        panelNorte.setLayout(new BoxLayout(panelNorte, BoxLayout.Y_AXIS));
        panelNorte.setBackground(COLOR_FONDO);

        // 1. Indicador visual de privilegios de Administrador
        boolean esAdmin = limpiadorService.esAdministrador();
        JLabel lblPrivilegios = new JLabel(
                esAdmin
                        ? " [OK] Ejecutando como ADMINISTRADOR (Acceso total a todas las carpetas)"
                        : " [AVISO] Modo USUARIO NORMAL (Las carpetas de Windows requieren ejecutar como Administrador)"
        );
        lblPrivilegios.setOpaque(true);
        lblPrivilegios.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblPrivilegios.setBorder(new EmptyBorder(6, 10, 6, 10));
        lblPrivilegios.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        lblPrivilegios.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (esAdmin) {
            lblPrivilegios.setBackground(new Color(210, 240, 218));
            lblPrivilegios.setForeground(new Color(20, 100, 40));
        } else {
            lblPrivilegios.setBackground(new Color(250, 232, 200));
            lblPrivilegios.setForeground(new Color(150, 85, 10));
        }

        panelNorte.add(lblPrivilegios);
        panelNorte.add(Box.createVerticalStrut(8));

        // 2. Contenedor de Checkboxes
        JPanel panelOpciones = new JPanel();
        panelOpciones.setLayout(new BoxLayout(panelOpciones, BoxLayout.Y_AXIS));
        panelOpciones.setBorder(BorderFactory.createTitledBorder("Selecciona las ubicaciones a limpiar:"));
        panelOpciones.setBackground(COLOR_PANEL_OPCIONES);
        panelOpciones.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (RutaLimpieza ruta : RutaLimpieza.values()) {
            JCheckBox checkBox = new JCheckBox(ruta.getDescripcion(), ruta.isSeleccionadaPorDefecto());
            checkBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
            checkBox.setBorder(new EmptyBorder(3, 5, 3, 5));
            checkBox.setOpaque(false); // Deja ver el color gris del panel contenedor
            mapaCheckboxes.put(checkBox, ruta);
            panelOpciones.add(checkBox);
        }

        // 3. Botones rápidos de selección
        JPanel panelBotonesSeleccion = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panelBotonesSeleccion.setOpaque(false);
        panelBotonesSeleccion.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnMarcarTodas = new JButton("Marcar todas");
        btnMarcarTodas.setFont(new Font("SansSerif", Font.PLAIN, 11));
        btnMarcarTodas.addActionListener(e -> cambiarSeleccionTodas(true));

        JButton btnDesmarcarTodas = new JButton("Desmarcar todas");
        btnDesmarcarTodas.setFont(new Font("SansSerif", Font.PLAIN, 11));
        btnDesmarcarTodas.addActionListener(e -> cambiarSeleccionTodas(false));

        panelBotonesSeleccion.add(btnMarcarTodas);
        panelBotonesSeleccion.add(btnDesmarcarTodas);
        panelOpciones.add(panelBotonesSeleccion);

        panelNorte.add(panelOpciones);
        add(panelNorte, BorderLayout.NORTH);

        // --- PANEL CENTRAL: Consola oscura ---
        areaLog = new JTextArea();
        areaLog.setEditable(false);
        areaLog.setFont(new Font("Consolas", Font.PLAIN, 12));
        areaLog.setBackground(new Color(30, 30, 30));
        areaLog.setForeground(new Color(220, 220, 220));
        areaLog.setMargin(new Insets(10, 10, 10, 10));
        areaLog.setText("Listo para limpiar. Selecciona las rutas arriba y pulsa el botón inferior.\n");

        JScrollPane scrollPane = new JScrollPane(areaLog);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(130, 135, 145)));
        add(scrollPane, BorderLayout.CENTER);

        // --- PANEL SUR ---
        JPanel panelSur = new JPanel(new BorderLayout(8, 8));
        panelSur.setBackground(COLOR_FONDO);

        barraProgreso = new JProgressBar();
        barraProgreso.setStringPainted(true);
        barraProgreso.setString("En espera");
        panelSur.add(barraProgreso, BorderLayout.NORTH);

        lblResumenRapido = new JLabel("Espacio recuperado en esta sesión: 0 B");
        lblResumenRapido.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblResumenRapido.setForeground(new Color(25, 65, 115));
        panelSur.add(lblResumenRapido, BorderLayout.CENTER);

        btnLimpiar = new JButton("Iniciar Limpieza Seleccionada");
        btnLimpiar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnLimpiar.setBackground(new Color(0, 120, 215));
        btnLimpiar.setForeground(Color.WHITE);
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.setPreferredSize(new Dimension(0, 42));
        btnLimpiar.addActionListener(e -> validarYEjecutarLimpieza());
        panelSur.add(btnLimpiar, BorderLayout.SOUTH);

        add(panelSur, BorderLayout.SOUTH);
    }

    private void cambiarSeleccionTodas(boolean marcar) {
        for (JCheckBox checkBox : mapaCheckboxes.keySet()) {
            checkBox.setSelected(marcar);
        }
    }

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

    private void iniciarProcesoAsincrono(List<RutaLimpieza> rutasSeleccionadas) {
        btnLimpiar.setEnabled(false);
        barraProgreso.setIndeterminate(true);
        barraProgreso.setString("Limpiando archivos temporales...");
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
                    areaLog.append(" - Elementos eliminados: " + resultado.getArchivosEliminados() + "\n");
                    areaLog.append(" - Omitidos (en uso / sin permisos): " + resultado.getArchivosOmitidos() + "\n");
                    areaLog.append(" - Espacio total liberado: " + resultado.getEspacioFormateado() + "\n");

                    lblResumenRapido.setText("Espacio recuperado en esta sesión: " + resultado.getEspacioFormateado());
                    barraProgreso.setString("¡Limpieza completada!");
                } catch (Exception ex) {
                    areaLog.append("[ERROR CRÍTICO] " + ex.getMessage());
                    barraProgreso.setString("Error en el proceso");
                } finally {
                    barraProgreso.setIndeterminate(false);
                    barraProgreso.setValue(100);
                    btnLimpiar.setEnabled(true);
                }
            }
        };

        worker.execute();
    }
}


