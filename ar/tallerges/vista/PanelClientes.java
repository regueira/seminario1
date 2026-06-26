package ar.tallerges.vista;

import ar.tallerges.controlador.GestorCliente;
import ar.tallerges.modelo.Cliente;
import ar.tallerges.modelo.OrdenException;
import ar.tallerges.modelo.Vehiculo;
import ar.tallerges.modelo.dao.DAOException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/**
 * Vista del subsistema Cliente (patrón MVC). Permite registrar clientes y sus vehículos, y
 * consulta la información a través del controlador GestorCliente. Los encabezados de las
 * tablas se definen con arreglos de String (estructura de tamaño fijo), mientras que las filas
 * provienen de listas dinámicas (ArrayList) devueltas por los DAO: uso complementario de ambas.
 */
public class PanelClientes extends JPanel implements Recargable {

    private final GestorCliente gestor = new GestorCliente();

    private final JTextField txtNombre = new JTextField(14);
    private final JTextField txtDni = new JTextField(9);
    private final JTextField txtTelefono = new JTextField(9);
    private final JTextField txtEmail = new JTextField(13);
    private final JTextField txtDireccion = new JTextField(13);

    private final DefaultTableModel modeloClientes;
    private final DefaultTableModel modeloVehiculos;
    private final JTable tablaClientes;
    private final JTable tablaVehiculos;

    private List<Cliente> clientes;

    public PanelClientes() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formulario = new JPanel(new WrapLayout(FlowLayout.LEFT));
        formulario.setBorder(BorderFactory.createTitledBorder("Nuevo cliente"));
        formulario.add(new JLabel("Nombre:"));     formulario.add(txtNombre);
        formulario.add(new JLabel("DNI:"));        formulario.add(txtDni);
        formulario.add(new JLabel("Teléfono:"));   formulario.add(txtTelefono);
        formulario.add(new JLabel("Email:"));      formulario.add(txtEmail);
        formulario.add(new JLabel("Dirección:"));  formulario.add(txtDireccion);
        JButton btnRegistrar = new JButton("Registrar cliente");
        formulario.add(btnRegistrar);
        add(formulario, BorderLayout.NORTH);

        String[] columnasClientes = {"ID", "Nombre", "DNI", "Teléfono", "Email"};
        modeloClientes = crearModeloNoEditable(columnasClientes);
        tablaClientes = new JTable(modeloClientes);

        String[] columnasVehiculos = {"ID", "Marca", "Modelo", "Año", "Patente", "KM"};
        modeloVehiculos = crearModeloNoEditable(columnasVehiculos);
        tablaVehiculos = new JTable(modeloVehiculos);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                envolver("Clientes registrados", tablaClientes),
                envolver("Vehículos del cliente seleccionado", tablaVehiculos));
        split.setResizeWeight(0.6);
        add(split, BorderLayout.CENTER);

        JButton btnVehiculo = new JButton("Agregar vehículo al cliente seleccionado");
        add(btnVehiculo, BorderLayout.SOUTH);

        btnRegistrar.addActionListener(e -> registrarCliente());
        btnVehiculo.addActionListener(e -> agregarVehiculo());
        tablaClientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarVehiculos();
        });

        cargarClientes();
    }

    private DefaultTableModel crearModeloNoEditable(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private JScrollPane envolver(String titulo, JTable tabla) {
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder(titulo));
        return scroll;
    }

    // Refresca el listado de clientes al activarse la pestaña
    @Override
    public void recargar() {
        cargarClientes();
    }

    // Recupera los clientes desde la base y los vuelca en la tabla
    private void cargarClientes() {
        try {
            clientes = gestor.listarClientes();
            modeloClientes.setRowCount(0);
            for (Cliente c : clientes) {
                modeloClientes.addRow(new Object[]{
                        c.getId(), c.getNombre(), c.getDni(), c.getTelefono(), c.getEmail()});
            }
        } catch (DAOException ex) {
            mostrarError(ex);
        }
    }

    // Recupera los vehículos del cliente seleccionado en la tabla
    private void cargarVehiculos() {
        int fila = tablaClientes.getSelectedRow();
        modeloVehiculos.setRowCount(0);
        if (fila < 0 || clientes == null) {
            return;
        }
        Cliente cliente = clientes.get(fila);
        try {
            for (Vehiculo v : gestor.listarVehiculos(cliente.getId())) {
                modeloVehiculos.addRow(new Object[]{
                        v.getId(), v.getMarca(), v.getModelo(), v.getAnio(),
                        v.getPatente(), v.getKilometraje()});
            }
        } catch (DAOException ex) {
            mostrarError(ex);
        }
    }

    private void registrarCliente() {
        if (txtNombre.getText().trim().isEmpty() || txtDni.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre y el DNI son obligatorios.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            gestor.registrarCliente(txtNombre.getText().trim(), txtDni.getText().trim(),
                    txtTelefono.getText().trim(), txtEmail.getText().trim(), txtDireccion.getText().trim());
            limpiarFormulario();
            cargarClientes();
            JOptionPane.showMessageDialog(this, "Cliente registrado correctamente.");
        } catch (DAOException ex) {
            mostrarError(ex);
        }
    }

    // Abre un diálogo para cargar los datos del vehículo y delega el alta en el controlador
    private void agregarVehiculo() {
        int fila = tablaClientes.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccioná primero un cliente de la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Cliente cliente = clientes.get(fila);

        JTextField marca = new JTextField();
        JTextField modelo = new JTextField();
        JTextField anio = new JTextField();
        JTextField patente = new JTextField();
        JTextField km = new JTextField();
        JPanel panel = new JPanel(new GridLayout(0, 2, 4, 4));
        panel.add(new JLabel("Marca:"));        panel.add(marca);
        panel.add(new JLabel("Modelo:"));       panel.add(modelo);
        panel.add(new JLabel("Año:"));          panel.add(anio);
        panel.add(new JLabel("Patente:"));      panel.add(patente);
        panel.add(new JLabel("Kilometraje:"));  panel.add(km);

        int opcion = JOptionPane.showConfirmDialog(this, panel,
                "Nuevo vehículo para " + cliente.getNombre(), JOptionPane.OK_CANCEL_OPTION);
        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            int anioNum = Integer.parseInt(anio.getText().trim());
            int kmNum = Integer.parseInt(km.getText().trim());
            gestor.registrarVehiculo(cliente.getId(), marca.getText().trim(), modelo.getText().trim(),
                    anioNum, patente.getText().trim().toUpperCase(), kmNum);
            cargarVehiculos();
            JOptionPane.showMessageDialog(this, "Vehículo registrado correctamente.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El año y el kilometraje deben ser números enteros.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (OrdenException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Regla de negocio", JOptionPane.WARNING_MESSAGE);
        } catch (DAOException ex) {
            mostrarError(ex);
        }
    }

    private void limpiarFormulario() {
        txtNombre.setText("");
        txtDni.setText("");
        txtTelefono.setText("");
        txtEmail.setText("");
        txtDireccion.setText("");
    }

    private void mostrarError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Error de base de datos", JOptionPane.ERROR_MESSAGE);
    }
}
