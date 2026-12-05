package ui;

import model.ResultadoLimpieza;
import service.LimpiadorService;

import javax.swing.*;
import java.awt.*;

/**
 * Interfaz gráfica principal construida con Swing.
 */
public class VentanaPrincipal extends JFrame {

    private final LimpiadorService limpiadorService;
    private JTextArea areaLog;
    private JButton btnLimpiar;

    public VentanaPrincipal(LimpiadorService limpiadorService) {
        this.limpiadorService = limpiadorService;
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("CleanFileTemp - Arquitectura SOLID");
        setSize(580, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
    }

    private void inicializarComponentes() {
        JLabel lblRuta = new JLabel("Directorio objetivo: " + limpiadorService.obtenerRutaObjetivo());
        lblRuta.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));
        add(lblRuta, BorderLayout.NORTH);

        areaLog = new JTextArea();
        areaLog.setEditable(false);
        areaLog.setFont(new Font("Consolas", Font.PLAIN, 12));
        add(new JScrollPane(areaLog), BorderLayout.CENTER);

        btnLimpiar = new JButton("Iniciar Limpieza");
        btnLimpiar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnLimpiar.addActionListener(e -> iniciarProcesoAsincrono());
        add(btnLimpiar, BorderLayout.SOUTH);
    }

    private void iniciarProcesoAsincrono() {
        btnLimpiar.setEnabled(false);
        areaLog.setText("Analizando y limpiando archivos temporales...\n\n");

        SwingWorker<ResultadoLimpieza, Void> worker = new SwingWorker<>() {
            @Override
            protected ResultadoLimpieza doInBackground() {
                return limpiadorService.ejecutarLimpieza();
            }

            @Override
            protected void done() {
                try {
                    ResultadoLimpieza resultado = get();
                    areaLog.append(resultado.getDetalleLog());
                    areaLog.append("\n========================================\n");
                    areaLog.append("RESUMEN DE EJECUCIÓN:\n");
                    areaLog.append(" - Elementos eliminados: " + resultado.getArchivosEliminados() + "\n");
                    areaLog.append(" - Omitidos (en uso por el SO): " + resultado.getArchivosOmitidos() + "\n");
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
