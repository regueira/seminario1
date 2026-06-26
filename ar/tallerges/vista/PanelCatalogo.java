package ar.tallerges.vista;

import ar.tallerges.controlador.GestorCatalogo;
import ar.tallerges.modelo.ItemCatalogo;
import ar.tallerges.modelo.TipoItem;
import ar.tallerges.modelo.dao.DAOException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/**
 * Vista del subsistema Catálogo (patrón MVC). Permite dar de alta servicios y repuestos y
 * listar el catálogo unificado. Delega la lógica en el controlador GestorCatalogo.
 */
public class PanelCatalogo extends JPanel implements Recargable {

    private final GestorCatalogo gestor = new GestorCatalogo();

    private final JComboBox<TipoItem> cmbTipo = new JComboBox<>(TipoItem.values());
    private final JTextField txtNombre = new JTextField(14);
    private final JTextField txtDescripcion = new JTextField(16);
    private final JTextField txtPrecio = new JTextField(8);
    private final JTextField txtCategoria = new JTextField(12);

    private final DefaultTableModel modelo;

    public PanelCatalogo() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formulario = new JPanel(new WrapLayout(FlowLayout.LEFT));
        formulario.setBorder(BorderFactory.createTitledBorder("Nuevo ítem del catálogo"));
        formulario.add(new JLabel("Tipo:"));        formulario.add(cmbTipo);
        formulario.add(new JLabel("Nombre:"));      formulario.add(txtNombre);
        formulario.add(new JLabel("Descripción:")); formulario.add(txtDescripcion);
        formulario.add(new JLabel("Precio:"));      formulario.add(txtPrecio);
        formulario.add(new JLabel("Categoría:"));   formulario.add(txtCategoria);
        JButton btnAgregar = new JButton("Agregar al catálogo");
        formulario.add(btnAgregar);
        add(formulario, BorderLayout.NORTH);

        String[] columnas = {"ID", "Tipo", "Nombre", "Precio", "Categoría"};
        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        JScrollPane scroll = new JScrollPane(new JTable(modelo));
        scroll.setBorder(BorderFactory.createTitledBorder("Catálogo de servicios y repuestos"));
        add(scroll, BorderLayout.CENTER);

        btnAgregar.addActionListener(e -> agregar());
        cargar();
    }

    // Refresca el catálogo al activarse la pestaña
    @Override
    public void recargar() {
        cargar();
    }

    // Recupera el catálogo completo desde la base
    private void cargar() {
        try {
            modelo.setRowCount(0);
            List<ItemCatalogo> items = gestor.listarCatalogo();
            for (ItemCatalogo item : items) {
                modelo.addRow(new Object[]{
                        item.getId(), item.getTipo(), item.getNombre(),
                        String.format("$%.2f", item.getPrecioUnitario()), item.getCategoria()});
            }
        } catch (DAOException ex) {
            mostrarError(ex);
        }
    }

    private void agregar() {
        if (txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            TipoItem tipo = (TipoItem) cmbTipo.getSelectedItem();
            gestor.agregarItem(tipo, txtNombre.getText().trim(), txtDescripcion.getText().trim(),
                    precio, txtCategoria.getText().trim());
            txtNombre.setText("");
            txtDescripcion.setText("");
            txtPrecio.setText("");
            txtCategoria.setText("");
            cargar();
            JOptionPane.showMessageDialog(this, "Ítem agregado al catálogo.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El precio debe ser un número (ej: 15000.00).",
                    "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (DAOException ex) {
            mostrarError(ex);
        }
    }

    private void mostrarError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Error de base de datos", JOptionPane.ERROR_MESSAGE);
    }
}
