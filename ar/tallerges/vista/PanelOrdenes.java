package ar.tallerges.vista;

import ar.tallerges.controlador.GestorCliente;
import ar.tallerges.controlador.GestorOrdenTrabajo;
import ar.tallerges.modelo.Cliente;
import ar.tallerges.modelo.EstadoOrden;
import ar.tallerges.modelo.Mecanico;
import ar.tallerges.modelo.OrdenException;
import ar.tallerges.modelo.OrdenTrabajo;
import ar.tallerges.modelo.Vehiculo;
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
import java.time.LocalDate;
import java.util.List;

/**
 * Vista del subsistema Orden (patrón MVC). Es el proceso core del sistema: permite crear
 * órdenes de trabajo asociadas a un vehículo y un mecánico, listarlas y avanzar su estado.
 * El resumen por estado se arma recorriendo un arreglo de conteos indexado por el ordinal
 * del enum EstadoOrden.
 */
public class PanelOrdenes extends JPanel implements Recargable {

    private final GestorOrdenTrabajo gestor = new GestorOrdenTrabajo();
    private final GestorCliente gestorCliente = new GestorCliente();

    private final JComboBox<Cliente> cmbCliente = new JComboBox<>();
    private final JComboBox<Vehiculo> cmbVehiculo = new JComboBox<>();
    private final JComboBox<Mecanico> cmbMecanico = new JComboBox<>();
    private final JTextField txtDescripcion = new JTextField(18);
    private final JTextField txtFechaIngreso = new JTextField(9);
    private final JTextField txtFechaEstimada = new JTextField(9);

    private final DefaultTableModel modeloOrdenes;
    private final JTable tablaOrdenes;
    private final JLabel lblResumen = new JLabel(" ");

    private List<OrdenTrabajo> ordenes;

    public PanelOrdenes() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formulario = new JPanel(new WrapLayout(FlowLayout.LEFT));
        formulario.setBorder(BorderFactory.createTitledBorder("Nueva orden de trabajo"));
        formulario.add(new JLabel("Cliente:"));    formulario.add(cmbCliente);
        formulario.add(new JLabel("Vehículo:"));   formulario.add(cmbVehiculo);
        formulario.add(new JLabel("Mecánico:"));   formulario.add(cmbMecanico);
        formulario.add(new JLabel("Problema:"));   formulario.add(txtDescripcion);
        formulario.add(new JLabel("Ingreso:"));    formulario.add(txtFechaIngreso);
        formulario.add(new JLabel("Entrega est.:")); formulario.add(txtFechaEstimada);
        JButton btnCrear = new JButton("Crear orden");
        formulario.add(btnCrear);
        add(formulario, BorderLayout.NORTH);

        String[] columnas = {"Número", "Vehículo", "Mecánico", "Estado", "Ingreso"};
        modeloOrdenes = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tablaOrdenes = new JTable(modeloOrdenes);
        JScrollPane scroll = new JScrollPane(tablaOrdenes);
        scroll.setBorder(BorderFactory.createTitledBorder("Órdenes de trabajo"));
        add(scroll, BorderLayout.CENTER);

        JPanel sur = new JPanel(new BorderLayout());
        JButton btnAvanzar = new JButton("Avanzar estado de la orden seleccionada");
        sur.add(btnAvanzar, BorderLayout.WEST);
        sur.add(lblResumen, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);

        txtFechaIngreso.setText(LocalDate.now().toString());

        btnCrear.addActionListener(e -> crearOrden());
        btnAvanzar.addActionListener(e -> avanzarEstado());
        cmbCliente.addActionListener(e -> cargarVehiculosDelCliente());

        cargarCombos();
        cargarOrdenes();
    }

    // Refresca clientes/mecánicos y la lista de órdenes al activarse la pestaña
    @Override
    public void recargar() {
        cargarCombos();
        cargarOrdenes();
    }

    // Carga los combos de clientes y mecánicos al iniciar el panel
    private void cargarCombos() {
        try {
            cmbCliente.removeAllItems();
            for (Cliente c : gestorCliente.listarClientes()) {
                cmbCliente.addItem(c);
            }
            cmbMecanico.removeAllItems();
            for (Mecanico m : gestor.listarMecanicos()) {
                cmbMecanico.addItem(m);
            }
            cargarVehiculosDelCliente();
        } catch (DAOException ex) {
            mostrarError(ex);
        }
    }

    private void cargarVehiculosDelCliente() {
        Cliente cliente = (Cliente) cmbCliente.getSelectedItem();
        cmbVehiculo.removeAllItems();
        if (cliente == null) {
            return;
        }
        try {
            for (Vehiculo v : gestorCliente.listarVehiculos(cliente.getId())) {
                cmbVehiculo.addItem(v);
            }
        } catch (DAOException ex) {
            mostrarError(ex);
        }
    }

    // Recupera todas las órdenes y actualiza la tabla y el resumen por estado
    private void cargarOrdenes() {
        try {
            ordenes = gestor.listarOrdenes();
            modeloOrdenes.setRowCount(0);
            for (OrdenTrabajo o : ordenes) {
                String vehiculo = o.getVehiculo().getMarca() + " " + o.getVehiculo().getModelo()
                        + " (" + o.getVehiculo().getPatente() + ")";
                String mecanico = o.getMecanico() != null ? o.getMecanico().getNombre() : "Sin asignar";
                modeloOrdenes.addRow(new Object[]{
                        o.getNumero(), vehiculo, mecanico, o.getEstado(), o.getFechaIngreso()});
            }
            actualizarResumen();
        } catch (DAOException ex) {
            mostrarError(ex);
        }
    }

    // Construye el texto del resumen recorriendo el arreglo de conteos por estado
    private void actualizarResumen() throws DAOException {
        int[] conteos = gestor.resumenPorEstado();
        EstadoOrden[] estados = EstadoOrden.values();
        StringBuilder sb = new StringBuilder("   Órdenes por estado:  ");
        for (int i = 0; i < estados.length; i++) {
            sb.append(estados[i]).append(" = ").append(conteos[i]).append("    ");
        }
        lblResumen.setText(sb.toString());
    }

    private void crearOrden() {
        Vehiculo vehiculo = (Vehiculo) cmbVehiculo.getSelectedItem();
        Mecanico mecanico = (Mecanico) cmbMecanico.getSelectedItem();
        if (vehiculo == null) {
            JOptionPane.showMessageDialog(this, "El cliente seleccionado no tiene vehículos registrados.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (txtDescripcion.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresá la descripción del problema.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            OrdenTrabajo orden = gestor.crearOrden(vehiculo, mecanico,
                    txtDescripcion.getText().trim(),
                    txtFechaIngreso.getText().trim(),
                    txtFechaEstimada.getText().trim());
            txtDescripcion.setText("");
            txtFechaEstimada.setText("");
            cargarOrdenes();
            JOptionPane.showMessageDialog(this, "Orden creada: " + orden.getNumero()
                    + " (estado " + orden.getEstado() + ").");
        } catch (DAOException ex) {
            mostrarError(ex);
        }
    }

    private void avanzarEstado() {
        int fila = tablaOrdenes.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccioná una orden de la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        OrdenTrabajo orden = ordenes.get(fila);
        EstadoOrden estadoAnterior = orden.getEstado();
        try {
            gestor.avanzarEstado(orden);
            cargarOrdenes();
            JOptionPane.showMessageDialog(this, "Orden " + orden.getNumero() + ": "
                    + estadoAnterior + " → " + orden.getEstado());
        } catch (OrdenException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Regla de negocio", JOptionPane.WARNING_MESSAGE);
        } catch (DAOException ex) {
            mostrarError(ex);
        }
    }

    private void mostrarError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Error de base de datos", JOptionPane.ERROR_MESSAGE);
    }
}
