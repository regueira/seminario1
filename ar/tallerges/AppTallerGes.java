package ar.tallerges;

import ar.tallerges.vista.VentanaPrincipal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada del sistema TallerGes (versión TP4: MVC + interfaz Swing + persistencia JDBC).
 * Inicializa la interfaz gráfica en el hilo de despacho de eventos de Swing (Event Dispatch
 * Thread), según la práctica recomendada para aplicaciones de escritorio.
 */
public class AppTallerGes {

    public static void main(String[] args) {
        // Aplica el aspecto nativo del sistema operativo; si falla, continúa con el aspecto por defecto
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("No se pudo aplicar el aspecto del sistema: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
