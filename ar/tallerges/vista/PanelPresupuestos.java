package ar.tallerges.vista;

import ar.tallerges.controlador.GestorCatalogo;
import ar.tallerges.controlador.GestorOrdenTrabajo;
import ar.tallerges.controlador.GestorPresupuesto;
import ar.tallerges.modelo.DetallePresupuesto;
import ar.tallerges.modelo.EstadoOrden;
import ar.tallerges.modelo.ItemCatalogo;
import ar.tallerges.modelo.OrdenException;
import ar.tallerges.modelo.OrdenTrabajo;
import ar.tallerges.modelo.Presupuesto;
import ar.tallerges.modelo.dao.DAOException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Vista del subsistema Presupuesto (patrón MVC). Permite armar un presupuesto para una orden
 * agregando ítems del catálogo (que se acumulan en una lista en memoria) y luego persistirlo
 * de forma transaccional. También lista los presupuestos ya cargados de la orden seleccionada
 * y permite editarlos, aprobarlos o eliminarlos mientras estén pendientes (un presupuesto
 * aprobado queda bloqueado).
 */
public class PanelPresupuestos extends JPanel implements Recargable {

    private final GestorPresupuesto gestor = new GestorPresupuesto();
    private final GestorOrdenTrabajo gestorOrden = new GestorOrdenTrabajo();
    private final GestorCatalogo gestorCatalogo = new GestorCatalogo();

    private final JComboBox<OrdenTrabajo> cmbOrden = new JComboBox<>();
    private final JComboBox<ItemCatalogo> cmbItem = new JComboBox<>();
    private final JTextField txtCantidad = new JTextField("1", 4);
    private final JCheckBox chkAprobado = new JCheckBox("Aprobado");
    private final JLabel lblTotal = new JLabel("Total: $0.00");

    private final JPanel formulario = new JPanel(new WrapLayout(FlowLayout.LEFT));
    private final JButton btnGuardar = new JButton("Guardar presupuesto");
    private final JButton btnQuitarItem = new JButton("Quitar ítem seleccionado");
    private final JButton btnEditar = new JButton("Editar");
    private final JButton btnAprobar = new JButton("Aprobar");
    private final JButton btnEliminar = new JButton("Eliminar");
    private final JButton btnCancelarEdicion = new JButton("Cancelar edición");

    private final DefaultTableModel modeloDetalles;
    private final DefaultTableModel modeloPresupuestos;
    private final JTable tablaDetalles;
    private final JTable tablaPresupuestos;

    // Líneas del presupuesto en construcción, mantenidas en memoria antes de persistir
    private final List<DetallePresupuesto> detalles = new ArrayList<>();
    // Presupuestos actualmente listados, para mapear la fila seleccionada al objeto del modelo
    private final List<Presupuesto> presupuestosCargados = new ArrayList<>();
    // Presupuesto que se está editando; null cuando el formulario está en modo alta
    private Presupuesto presupuestoEnEdicion;

    public PanelPresupuestos() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        formulario.setBorder(BorderFactory.createTitledBorder("Nuevo presupuesto"));
        formulario.add(new JLabel("Orden:"));      formulario.add(cmbOrden);
        formulario.add(new JLabel("Ítem:"));       formulario.add(cmbItem);
        formulario.add(new JLabel("Cantidad:"));   formulario.add(txtCantidad);
        JButton btnAgregar = new JButton("Agregar ítem");
        formulario.add(btnAgregar);
        formulario.add(chkAprobado);
        formulario.add(btnGuardar);
        add(formulario, BorderLayout.NORTH);

        String[] colsDetalle = {"Ítem", "Cantidad", "P. unitario", "Subtotal"};
        modeloDetalles = crearModeloNoEditable(colsDetalle);
        tablaDetalles = new JTable(modeloDetalles);

        String[] colsPresupuestos = {"Número", "Fecha", "Total", "Estado"};
        modeloPresupuestos = crearModeloNoEditable(colsPresupuestos);
        tablaPresupuestos = new JTable(modeloPresupuestos);

        JScrollPane scrollDetalle = new JScrollPane(tablaDetalles);
        scrollDetalle.setBorder(BorderFactory.createTitledBorder("Detalle del presupuesto en construcción"));

        // Barra para quitar un concepto del detalle en construcción (aplica en alta y en edición)
        JPanel barraDetalle = new JPanel(new WrapLayout(FlowLayout.LEFT));
        barraDetalle.add(btnQuitarItem);
        JPanel panelDetalle = new JPanel(new BorderLayout(0, 4));
        panelDetalle.add(scrollDetalle, BorderLayout.CENTER);
        panelDetalle.add(barraDetalle, BorderLayout.SOUTH);

        JScrollPane scrollPresupuestos = new JScrollPane(tablaPresupuestos);
        scrollPresupuestos.setBorder(BorderFactory.createTitledBorder("Presupuestos de la orden"));

        // Barra de acciones sobre el presupuesto seleccionado de la lista
        JPanel barraAcciones = new JPanel(new WrapLayout(FlowLayout.LEFT));
        barraAcciones.add(btnEditar);
        barraAcciones.add(btnAprobar);
        barraAcciones.add(btnEliminar);
        btnCancelarEdicion.setVisible(false);
        barraAcciones.add(btnCancelarEdicion);

        JPanel panelInferior = new JPanel(new BorderLayout(0, 4));
        panelInferior.add(scrollPresupuestos, BorderLayout.CENTER);
        panelInferior.add(barraAcciones, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelDetalle, panelInferior);
        split.setResizeWeight(0.55);
        add(split, BorderLayout.CENTER);

        add(lblTotal, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> agregarDetalle());
        btnQuitarItem.addActionListener(e -> quitarDetalleSeleccionado());
        btnGuardar.addActionListener(e -> guardarPresupuesto());
        btnEditar.addActionListener(e -> editarSeleccionado());
        btnAprobar.addActionListener(e -> aprobarSeleccionado());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());
        btnCancelarEdicion.addActionListener(e -> salirModoEdicion());
        cmbOrden.addActionListener(e -> cargarPresupuestosDeLaOrden());

        cargarCombos();
    }

    private DefaultTableModel crearModeloNoEditable(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    // Refresca órdenes e ítems del catálogo al activarse la pestaña, salvo que haya una edición en curso
    @Override
    public void recargar() {
        if (presupuestoEnEdicion != null) {
            return;
        }
        cargarCombos();
    }

    private void cargarCombos() {
        try {
            cmbOrden.removeAllItems();
            for (OrdenTrabajo o : gestorOrden.listarOrdenes()) {
                cmbOrden.addItem(o);
            }
            cmbItem.removeAllItems();
            for (ItemCatalogo item : gestorCatalogo.listarCatalogo()) {
                cmbItem.addItem(item);
            }
            cargarPresupuestosDeLaOrden();
        } catch (DAOException ex) {
            mostrarError(ex);
        }
    }

    // Agrega un ítem como línea de detalle del presupuesto en construcción (lista en memoria)
    private void agregarDetalle() {
        ItemCatalogo item = (ItemCatalogo) cmbItem.getSelectedItem();
        if (item == null) {
            return;
        }
        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a cero.",
                        "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }
            DetallePresupuesto detalle = new DetallePresupuesto(item, cantidad);
            detalles.add(detalle);
            modeloDetalles.addRow(new Object[]{
                    item.getNombre(), cantidad,
                    String.format("$%.2f", detalle.getPrecioUnitario()),
                    String.format("$%.2f", detalle.calcularSubtotal())});
            actualizarTotal();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Quita del detalle en construcción la línea seleccionada (sirve tanto en alta como en edición)
    private void quitarDetalleSeleccionado() {
        int fila = tablaDetalles.getSelectedRow();
        if (fila < 0 || fila >= detalles.size()) {
            JOptionPane.showMessageDialog(this, "Seleccioná un ítem del detalle para quitarlo.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        detalles.remove(fila);
        modeloDetalles.removeRow(fila);
        actualizarTotal();
    }

    private void actualizarTotal() {
        double total = 0.0;
        for (DetallePresupuesto d : detalles) {
            total += d.calcularSubtotal();
        }
        lblTotal.setText(String.format("Total del presupuesto: $%.2f", total));
    }

    // Persiste el presupuesto: actualiza si está en modo edición, o da de alta uno nuevo en caso contrario
    private void guardarPresupuesto() {
        if (presupuestoEnEdicion != null) {
            actualizarPresupuesto();
            return;
        }
        OrdenTrabajo orden = (OrdenTrabajo) cmbOrden.getSelectedItem();
        if (orden == null) {
            JOptionPane.showMessageDialog(this, "Seleccioná una orden.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (detalles.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agregá al menos un ítem al presupuesto.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Presupuesto presupuesto = gestor.crearPresupuesto(orden, detalles, chkAprobado.isSelected());
            detalles.clear();
            modeloDetalles.setRowCount(0);
            actualizarTotal();
            chkAprobado.setSelected(false);
            cargarPresupuestosDeLaOrden();
            JOptionPane.showMessageDialog(this, "Presupuesto " + presupuesto.getNumero()
                    + " guardado por un total de $" + String.format("%.2f", presupuesto.calcularTotal()) + ".");
        } catch (DAOException ex) {
            mostrarError(ex);
        }
    }

    // Guarda los cambios del presupuesto en edición (reemplaza sus líneas de detalle)
    private void actualizarPresupuesto() {
        if (detalles.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El presupuesto debe tener al menos un ítem.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            gestor.actualizarPresupuesto(presupuestoEnEdicion, new ArrayList<>(detalles));
            String numero = presupuestoEnEdicion.getNumero();
            salirModoEdicion();
            cargarPresupuestosDeLaOrden();
            JOptionPane.showMessageDialog(this, "Presupuesto " + numero + " actualizado.");
        } catch (DAOException | OrdenException ex) {
            mostrarError(ex);
        }
    }

    // Carga el presupuesto seleccionado en el formulario para editar sus líneas
    private void editarSeleccionado() {
        Presupuesto p = presupuestoSeleccionado();
        if (p == null) {
            return;
        }
        if (p.isAprobado()) {
            JOptionPane.showMessageDialog(this,
                    "El presupuesto " + p.getNumero() + " está aprobado y no puede editarse.",
                    "Operación no permitida", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        entrarModoEdicion(p);
    }

    // Marca como aprobado el presupuesto seleccionado, previa confirmación
    private void aprobarSeleccionado() {
        Presupuesto p = presupuestoSeleccionado();
        if (p == null) {
            return;
        }
        if (p.isAprobado()) {
            JOptionPane.showMessageDialog(this,
                    "El presupuesto " + p.getNumero() + " ya está aprobado.",
                    "Operación no permitida", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Aprobar el presupuesto " + p.getNumero() + "? Una vez aprobado no podrá editarse ni eliminarse.",
                "Confirmar aprobación", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        OrdenTrabajo orden = (OrdenTrabajo) cmbOrden.getSelectedItem();
        EstadoOrden estadoPrevio = (orden != null) ? orden.getEstado() : null;
        try {
            gestor.aprobarPresupuesto(p, orden);
            cargarPresupuestosDeLaOrden();
            String mensaje = "Presupuesto " + p.getNumero() + " aprobado.";
            // Si la aprobación hizo avanzar la orden, se informa el nuevo estado
            if (orden != null && orden.getEstado() != estadoPrevio) {
                mensaje += "\nLa orden " + orden.getNumero() + " pasó a estado " + orden.getEstado() + ".";
            }
            JOptionPane.showMessageDialog(this, mensaje);
        } catch (DAOException | OrdenException ex) {
            mostrarError(ex);
        }
    }

    // Elimina el presupuesto seleccionado, previa confirmación
    private void eliminarSeleccionado() {
        Presupuesto p = presupuestoSeleccionado();
        if (p == null) {
            return;
        }
        if (p.isAprobado()) {
            JOptionPane.showMessageDialog(this,
                    "El presupuesto " + p.getNumero() + " está aprobado y no puede eliminarse.",
                    "Operación no permitida", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el presupuesto " + p.getNumero() + "? Esta acción no se puede deshacer.",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            gestor.eliminarPresupuesto(p);
            cargarPresupuestosDeLaOrden();
            JOptionPane.showMessageDialog(this, "Presupuesto " + p.getNumero() + " eliminado.");
        } catch (DAOException | OrdenException ex) {
            mostrarError(ex);
        }
    }

    // Devuelve el presupuesto correspondiente a la fila seleccionada, o null si no hay selección válida
    private Presupuesto presupuestoSeleccionado() {
        int fila = tablaPresupuestos.getSelectedRow();
        if (fila < 0 || fila >= presupuestosCargados.size()) {
            JOptionPane.showMessageDialog(this, "Seleccioná un presupuesto de la lista.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return presupuestosCargados.get(fila);
    }

    // Pasa el formulario a modo edición: carga los detalles del presupuesto y bloquea las acciones de alta
    private void entrarModoEdicion(Presupuesto p) {
        presupuestoEnEdicion = p;
        detalles.clear();
        modeloDetalles.setRowCount(0);
        for (DetallePresupuesto d : p.getDetalles()) {
            // Se copia el detalle con su precio congelado para no compartir las instancias del modelo
            DetallePresupuesto copia = new DetallePresupuesto(d.getItem(), d.getCantidad(), d.getPrecioUnitario());
            detalles.add(copia);
            modeloDetalles.addRow(new Object[]{
                    copia.getItem().getNombre(), copia.getCantidad(),
                    String.format("$%.2f", copia.getPrecioUnitario()),
                    String.format("$%.2f", copia.calcularSubtotal())});
        }
        actualizarTotal();

        formulario.setBorder(BorderFactory.createTitledBorder("Editando presupuesto " + p.getNumero()));
        formulario.repaint();
        btnGuardar.setText("Actualizar presupuesto");
        btnCancelarEdicion.setVisible(true);
        // La aprobación se hace con el botón Aprobar, no desde la edición
        chkAprobado.setSelected(false);
        chkAprobado.setEnabled(false);
        cmbOrden.setEnabled(false);
        btnEditar.setEnabled(false);
        btnAprobar.setEnabled(false);
        btnEliminar.setEnabled(false);
    }

    // Vuelve el formulario a modo alta y limpia el detalle en construcción
    private void salirModoEdicion() {
        presupuestoEnEdicion = null;
        detalles.clear();
        modeloDetalles.setRowCount(0);
        actualizarTotal();

        formulario.setBorder(BorderFactory.createTitledBorder("Nuevo presupuesto"));
        formulario.repaint();
        btnGuardar.setText("Guardar presupuesto");
        btnCancelarEdicion.setVisible(false);
        chkAprobado.setEnabled(true);
        cmbOrden.setEnabled(true);
        btnEditar.setEnabled(true);
        btnAprobar.setEnabled(true);
        btnEliminar.setEnabled(true);
    }

    private void cargarPresupuestosDeLaOrden() {
        OrdenTrabajo orden = (OrdenTrabajo) cmbOrden.getSelectedItem();
        modeloPresupuestos.setRowCount(0);
        presupuestosCargados.clear();
        if (orden == null) {
            return;
        }
        try {
            for (Presupuesto p : gestor.listarPorOrden(orden.getId())) {
                presupuestosCargados.add(p);
                modeloPresupuestos.addRow(new Object[]{
                        p.getNumero(), p.getFecha(),
                        String.format("$%.2f", p.calcularTotal()),
                        p.isAprobado() ? "Aprobado" : "Pendiente"});
            }
        } catch (DAOException ex) {
            mostrarError(ex);
        }
    }

    private void mostrarError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Error de base de datos", JOptionPane.ERROR_MESSAGE);
    }
}
