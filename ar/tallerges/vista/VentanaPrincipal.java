package ar.tallerges.vista;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import java.awt.Component;

/**
 * Ventana principal de la aplicación TallerGes. Actúa como menú principal del sistema:
 * organiza las funcionalidades en pestañas (clientes, catálogo, órdenes y presupuestos) y
 * ofrece una barra de menú con las acciones generales. Cada pestaña es una vista del patrón MVC.
 */
public class VentanaPrincipal extends JFrame {

    public VentanaPrincipal() {
        super("TallerGes — Sistema de Gestión para Taller Mecánico");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 620);
        setLocationRelativeTo(null);

        setJMenuBar(crearBarraMenu());

        JTabbedPane pestanias = new JTabbedPane();
        pestanias.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        pestanias.addTab("Clientes y vehículos", new PanelClientes());
        pestanias.addTab("Catálogo", new PanelCatalogo());
        pestanias.addTab("Órdenes de trabajo", new PanelOrdenes());
        pestanias.addTab("Presupuestos", new PanelPresupuestos());

        // Al cambiar de pestaña se recarga el panel seleccionado, para que refleje los datos
        // creados en otras pestañas (por ejemplo, una orden nueva debe aparecer en Presupuestos).
        pestanias.addChangeListener(e -> {
            Component seleccionado = pestanias.getSelectedComponent();
            if (seleccionado instanceof Recargable) {
                ((Recargable) seleccionado).recargar();
            }
        });

        add(pestanias);
    }

    private JMenuBar crearBarraMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.addActionListener(e -> System.exit(0));
        menuArchivo.add(itemSalir);

        JMenu menuAyuda = new JMenu("Ayuda");
        JMenuItem itemAcerca = new JMenuItem("Acerca de");
        itemAcerca.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "TallerGes v1.0\nSistema de Gestión para Taller Mecánico\n"
                        + "Seminario de Práctica de Informática — Universidad Siglo 21",
                "Acerca de TallerGes", JOptionPane.INFORMATION_MESSAGE));
        menuAyuda.add(itemAcerca);

        barra.add(menuArchivo);
        barra.add(menuAyuda);
        return barra;
    }
}
