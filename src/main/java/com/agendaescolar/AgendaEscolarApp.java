package com.agendaescolar;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

/**
 * Aplicación escolar hecha con Java Swing.
 * Incluye:
 * 1. Registro de tareas.
 * 2. Agenda de personas.
 * 3. Asignación de lockers sin repetir.
 * 4. Registro de asistencia de grupos a laboratorio.
 */
public class AgendaEscolarApp extends JFrame {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withLocale(new Locale("es", "MX"));
    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    private final Set<Integer> lockersAsignados = new HashSet<>();
    private final Set<String> personasConLocker = new HashSet<>();

    public AgendaEscolarApp() {
        setTitle("Sistema de Agenda y Laboratorios");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Tareas", crearPanelTareas());
        pestanas.addTab("Personas", crearPanelPersonas());
        pestanas.addTab("Lockers", crearPanelLockers());
        pestanas.addTab("Asistencia", crearPanelAsistencia());

        add(pestanas, BorderLayout.CENTER);
    }

    private JPanel crearPanelTareas() {
        JTextField txtTarea = new JTextField(18);
        JTextField txtFecha = new JTextField(10);
        JTextField txtLugar = new JTextField(15);
        JTextField txtHora = new JTextField(8);

        DefaultTableModel modelo = modeloNoEditable(
                "Tarea", "Fecha", "Lugar", "Hora");
        JTable tabla = new JTable(modelo);

        JPanel formulario = crearFormulario();
        agregarCampo(formulario, 0, "Tarea:", txtTarea);
        agregarCampo(formulario, 1, "Fecha (dd/MM/aaaa):", txtFecha);
        agregarCampo(formulario, 2, "Lugar:", txtLugar);
        agregarCampo(formulario, 3, "Hora (HH:mm):", txtHora);

        JButton btnRegistrar = new JButton("Registrar tarea");
        JButton btnEliminar = new JButton("Eliminar seleccionada");

        btnRegistrar.addActionListener(e -> {
            String tarea = txtTarea.getText().trim();
            String fecha = txtFecha.getText().trim();
            String lugar = txtLugar.getText().trim();
            String hora = txtHora.getText().trim();

            if (hayCamposVacios(tarea, fecha, lugar, hora)) {
                mostrarError("Completa todos los datos de la tarea.");
                return;
            }
            if (!esFechaValida(fecha)) {
                mostrarError("La fecha debe existir y tener formato dd/MM/aaaa.");
                return;
            }
            if (!esHoraValida(hora)) {
                mostrarError("La hora debe tener formato de 24 horas HH:mm.");
                return;
            }

            modelo.addRow(new Object[]{tarea, fecha, lugar, hora});
            limpiar(txtTarea, txtFecha, txtLugar, txtHora);
            mostrarExito("Tarea registrada correctamente.");
        });

        btnEliminar.addActionListener(e -> eliminarFilaSeleccionada(tabla, modelo));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnRegistrar);
        botones.add(btnEliminar);

        return construirPanelModulo(
                "Registro de tareas con fecha, lugar y hora",
                formulario, botones, tabla);
    }

    private JPanel crearPanelPersonas() {
        JTextField txtNombre = new JTextField(18);
        JTextField txtTelefono = new JTextField(14);
        JTextField txtCorreo = new JTextField(20);
        JTextField txtLugarConocido = new JTextField(18);

        DefaultTableModel modelo = modeloNoEditable(
                "Nombre", "Teléfono", "Correo", "Lugar donde lo conozco");
        JTable tabla = new JTable(modelo);

        JPanel formulario = crearFormulario();
        agregarCampo(formulario, 0, "Nombre:", txtNombre);
        agregarCampo(formulario, 1, "Teléfono:", txtTelefono);
        agregarCampo(formulario, 2, "Correo:", txtCorreo);
        agregarCampo(formulario, 3, "Lugar donde lo conozco:", txtLugarConocido);

        JButton btnRegistrar = new JButton("Registrar persona");
        JButton btnEliminar = new JButton("Eliminar seleccionada");

        btnRegistrar.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String correo = txtCorreo.getText().trim();
            String lugar = txtLugarConocido.getText().trim();

            if (hayCamposVacios(nombre, telefono, correo, lugar)) {
                mostrarError("Completa todos los datos de la persona.");
                return;
            }
            if (!telefono.matches("[0-9 +()-]{7,20}")) {
                mostrarError("Escribe un teléfono válido.");
                return;
            }
            if (!correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                mostrarError("Escribe un correo electrónico válido.");
                return;
            }

            modelo.addRow(new Object[]{nombre, telefono, correo, lugar});
            limpiar(txtNombre, txtTelefono, txtCorreo, txtLugarConocido);
            mostrarExito("Persona registrada correctamente.");
        });

        btnEliminar.addActionListener(e -> eliminarFilaSeleccionada(tabla, modelo));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnRegistrar);
        botones.add(btnEliminar);

        return construirPanelModulo(
                "Agenda de personas y datos de contacto",
                formulario, botones, tabla);
    }

    private JPanel crearPanelLockers() {
        JTextField txtNumeroLocker = new JTextField(10);
        JTextField txtPersona = new JTextField(20);

        DefaultTableModel modelo = modeloNoEditable(
                "Número de locker", "Persona asignada");
        JTable tabla = new JTable(modelo);

        JPanel formulario = crearFormulario();
        agregarCampo(formulario, 0, "Número de locker:", txtNumeroLocker);
        agregarCampo(formulario, 1, "Nombre de la persona:", txtPersona);

        JButton btnAsignar = new JButton("Asignar locker");
        JButton btnLiberar = new JButton("Liberar seleccionado");

        btnAsignar.addActionListener(e -> {
            String numeroTexto = txtNumeroLocker.getText().trim();
            String persona = txtPersona.getText().trim();

            if (hayCamposVacios(numeroTexto, persona)) {
                mostrarError("Completa el número de locker y la persona.");
                return;
            }

            int numeroLocker;
            try {
                numeroLocker = Integer.parseInt(numeroTexto);
            } catch (NumberFormatException ex) {
                mostrarError("El número de locker debe ser un número entero.");
                return;
            }

            if (numeroLocker <= 0) {
                mostrarError("El número de locker debe ser mayor que cero.");
                return;
            }

            String personaNormalizada = persona.toLowerCase().trim();

            if (lockersAsignados.contains(numeroLocker)) {
                mostrarError("El locker " + numeroLocker + " ya fue asignado.");
                return;
            }
            if (personasConLocker.contains(personaNormalizada)) {
                mostrarError("Esa persona ya tiene un locker asignado.");
                return;
            }

            lockersAsignados.add(numeroLocker);
            personasConLocker.add(personaNormalizada);
            modelo.addRow(new Object[]{numeroLocker, persona});
            limpiar(txtNumeroLocker, txtPersona);
            mostrarExito("Locker asignado correctamente.");
        });

        btnLiberar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) {
                mostrarError("Selecciona un locker de la tabla.");
                return;
            }

            int locker = Integer.parseInt(modelo.getValueAt(fila, 0).toString());
            String persona = modelo.getValueAt(fila, 1).toString().toLowerCase().trim();
            lockersAsignados.remove(locker);
            personasConLocker.remove(persona);
            modelo.removeRow(fila);
            mostrarExito("Locker liberado correctamente.");
        });

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnAsignar);
        botones.add(btnLiberar);

        return construirPanelModulo(
                "Asignación de lockers sin números repetidos",
                formulario, botones, tabla);
    }

    private JPanel crearPanelAsistencia() {
        JTextField txtHora = new JTextField(8);
        JTextField txtGrupo = new JTextField(15);
        JTextField txtLaboratorio = new JTextField(15);

        DefaultTableModel modelo = modeloNoEditable(
                "Hora de asistencia", "Nombre del grupo", "Laboratorio");
        JTable tabla = new JTable(modelo);

        JPanel formulario = crearFormulario();
        agregarCampo(formulario, 0, "Hora (HH:mm):", txtHora);
        agregarCampo(formulario, 1, "Nombre del grupo:", txtGrupo);
        agregarCampo(formulario, 2, "Laboratorio:", txtLaboratorio);

        JButton btnRegistrar = new JButton("Registrar asistencia");
        JButton btnEliminar = new JButton("Eliminar seleccionada");

        btnRegistrar.addActionListener(e -> {
            String hora = txtHora.getText().trim();
            String grupo = txtGrupo.getText().trim();
            String laboratorio = txtLaboratorio.getText().trim();

            if (hayCamposVacios(hora, grupo, laboratorio)) {
                mostrarError("Completa todos los datos de asistencia.");
                return;
            }
            if (!esHoraValida(hora)) {
                mostrarError("La hora debe tener formato de 24 horas HH:mm.");
                return;
            }

            modelo.addRow(new Object[]{hora, grupo, laboratorio});
            limpiar(txtHora, txtGrupo, txtLaboratorio);
            mostrarExito("Asistencia registrada correctamente.");
        });

        btnEliminar.addActionListener(e -> eliminarFilaSeleccionada(tabla, modelo));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnRegistrar);
        botones.add(btnEliminar);

        return construirPanelModulo(
                "Registro de asistencia de grupos a laboratorio",
                formulario, botones, tabla);
    }

    private JPanel construirPanelModulo(
            String titulo, JPanel formulario, JPanel botones, JTable tabla) {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(18f));

        JPanel superior = new JPanel(new BorderLayout());
        superior.add(lblTitulo, BorderLayout.NORTH);
        superior.add(formulario, BorderLayout.CENTER);
        superior.add(botones, BorderLayout.SOUTH);

        tabla.setFillsViewportHeight(true);
        tabla.setRowHeight(24);

        panel.add(superior, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        return panel;
    }

    private void agregarCampo(JPanel panel, int fila, String etiqueta, JTextField campo) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0;
        gbc.gridy = fila;
        panel.add(new JLabel(etiqueta), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(campo, gbc);
    }

    private DefaultTableModel modeloNoEditable(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void eliminarFilaSeleccionada(JTable tabla, DefaultTableModel modelo) {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            mostrarError("Selecciona un registro de la tabla.");
            return;
        }
        modelo.removeRow(fila);
        mostrarExito("Registro eliminado correctamente.");
    }

    private boolean hayCamposVacios(String... valores) {
        for (String valor : valores) {
            if (valor == null || valor.trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private boolean esFechaValida(String fecha) {
        try {
            LocalDate.parse(fecha, FORMATO_FECHA);
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    private boolean esHoraValida(String hora) {
        try {
            LocalTime.parse(hora, FORMATO_HORA);
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    private void limpiar(JTextField... campos) {
        for (JTextField campo : campos) {
            campo.setText("");
        }
        if (campos.length > 0) {
            campos[0].requestFocus();
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this, mensaje, "Dato incorrecto", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarExito(String mensaje) {
        JOptionPane.showMessageDialog(
                this, mensaje, "Operación correcta", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                System.out.println("No se pudo aplicar el estilo del sistema.");
            }

            AgendaEscolarApp ventana = new AgendaEscolarApp();
            ventana.pack();
            ventana.setVisible(true);
        });
    }
}
