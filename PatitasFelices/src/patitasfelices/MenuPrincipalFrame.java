package patitasfelices;

import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MenuPrincipalFrame extends JFrame {
    private Clinica clinica;
    private Empleado usuarioActual;

    // Modelos de tablas para refrescar datos en tiempo real
    private DefaultTableModel modEmpleados, modServicios, modMedicamentos, modReportes;
    private DefaultTableModel modClientes, modMascotas, modCitas, modAtenciones;
    private JComboBox<Cliente> cbMascotaDueno;
    private JComboBox<Mascota> cbCitaMascota;
    private JComboBox<Veterinario> cbCitaVet;
    private JComboBox<Servicio> cbCitaServicio;
    private JComboBox<Medicamento> cbAtencionMed;

    public MenuPrincipalFrame(Clinica clinica, Empleado usuarioActual) {
        this.clinica = clinica;
        this.usuarioActual = usuarioActual;

        setTitle("Patitas Felices - Usuario: " + usuarioActual.getNombreCompleto() + " [" + usuarioActual.obtenerRol() + "]");
        setSize(950, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Barra superior con información de rol y cierre de sesión
        JPanel barraTop = new JPanel(new BorderLayout());
        barraTop.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        JLabel lblInfo = new JLabel("Bienvenido(a): " + usuarioActual.getNombreCompleto() + " | Rol: " + usuarioActual.obtenerRol());
        lblInfo.setFont(new Font("Arial", Font.BOLD, 13));
        JButton btnSalir = new JButton("Cerrar Sesión");
        btnSalir.addActionListener(e -> {
            new LoginFrame(clinica).setVisible(true);
            this.dispose();
        });
        barraTop.add(lblInfo, BorderLayout.WEST);
        barraTop.add(btnSalir, BorderLayout.EAST);
        add(barraTop, BorderLayout.NORTH);

        // RF11: Mostrar módulos estrictamente según el rol autenticado
        JTabbedPane pestanas = new JTabbedPane();
        String rol = usuarioActual.obtenerRol();

        if (rol.equals("Administrador")) {
            pestanas.addTab("Gestión de Personal", crearPanelEmpleados());
            pestanas.addTab("Gestión de Servicios", crearPanelServicios());
            pestanas.addTab("Medicamentos e Inventario", crearPanelMedicamentos());
            pestanas.addTab("Reportes Gerenciales", crearPanelReportes());
        } else if (rol.equals("Recepcionista")) {
            pestanas.addTab("Gestión de Clientes", crearPanelClientes());
            pestanas.addTab("Gestión de Mascotas", crearPanelMascotas());
            pestanas.addTab("Programación de Citas", crearPanelCitas());
        } else if (rol.equals("Veterinario")) {
            pestanas.addTab("Atención Veterinaria y Facturación", crearPanelAtenciones());
            pestanas.addTab("Consulta Dosis e Inventario", crearPanelConsultaVet());
        }

        add(pestanas, BorderLayout.CENTER);
    }

    // ==================== MÓDULOS ADMINISTRADOR ====================
    private JPanel crearPanelEmpleados() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Datos del Empleado"));

        JTextField txtDni = new JTextField();
        JTextField txtNombres = new JTextField();
        JTextField txtApellidos = new JTextField();
        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        JComboBox<String> cbRol = new JComboBox<>(new String[]{"Administrador", "Recepcionista", "Veterinario"});

        form.add(new JLabel("DNI:")); form.add(txtDni);
        form.add(new JLabel("Nombres:")); form.add(txtNombres);
        form.add(new JLabel("Apellidos:")); form.add(txtApellidos);
        form.add(new JLabel("Usuario:")); form.add(txtUser);
        form.add(new JLabel("Contraseña:")); form.add(txtPass);
        form.add(new JLabel("Rol:")); form.add(cbRol);

        modEmpleados = new DefaultTableModel(new String[]{"DNI", "Nombres", "Apellidos", "Usuario", "Rol"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modEmpleados);
        refrescarTablaEmpleados();

        JPanel botones = new JPanel();
        JButton btnGuardar = new JButton("Registrar");
        JButton btnModificar = new JButton("Modificar Seleccionado");
        JButton btnEliminar = new JButton("Eliminar Seleccionado");

        btnGuardar.addActionListener(e -> {
            String dni = txtDni.getText().trim();
            String nom = txtNombres.getText().trim();
            String ape = txtApellidos.getText().trim();
            String usr = txtUser.getText().trim();
            String pwd = new String(txtPass.getPassword()).trim();
            String r = (String) cbRol.getSelectedItem();

            if (dni.isEmpty() || nom.isEmpty() || ape.isEmpty() || usr.isEmpty() || pwd.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.");
                return;
            }
            if (!dni.matches("\\d{8}")) {
                JOptionPane.showMessageDialog(this, "El DNI debe tener 8 dígitos numéricos.", "Validación", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Empleado nuevo;
            if (r.equals("Administrador")) nuevo = new Administrador(dni, nom, ape, usr, pwd);
            else if (r.equals("Recepcionista")) nuevo = new Recepcionista(dni, nom, ape, usr, pwd);
            else nuevo = new Veterinario(dni, nom, ape, usr, pwd);

            String res = clinica.registrarEmpleado(nuevo);
            if (res.equals("OK")) {
                refrescarTablaEmpleados();
                txtDni.setText(""); txtNombres.setText(""); txtApellidos.setText(""); txtUser.setText(""); txtPass.setText("");
                JOptionPane.showMessageDialog(this, "Empleado registrado correctamente.");
            } else {
                JOptionPane.showMessageDialog(this, res, "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnModificar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) { JOptionPane.showMessageDialog(this, "Seleccione un empleado de la tabla."); return; }
            Empleado emp = clinica.getEmpleados()[fila];
            if (!txtNombres.getText().trim().isEmpty()) emp.setNombres(txtNombres.getText().trim());
            if (!txtApellidos.getText().trim().isEmpty()) emp.setApellidos(txtApellidos.getText().trim());
            String nuevaClave = new String(txtPass.getPassword()).trim();
            if (!nuevaClave.isEmpty()) emp.setContrasena(nuevaClave);
            refrescarTablaEmpleados();
            JOptionPane.showMessageDialog(this, "Datos actualizados.");
        });

        btnEliminar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) { JOptionPane.showMessageDialog(this, "Seleccione un empleado."); return; }
            if (clinica.getEmpleados()[fila].getDni().equals(usuarioActual.getDni())) {
                JOptionPane.showMessageDialog(this, "No puede eliminarse a sí mismo.");
                return;
            }
            if (JOptionPane.showConfirmDialog(this, "¿Eliminar al empleado seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            String resDel = clinica.eliminarEmpleado(fila);
            refrescarTablaEmpleados();
            if (resDel.equals("OK")) {
                JOptionPane.showMessageDialog(this, "Empleado eliminado.");
            } else {
                JOptionPane.showMessageDialog(this, resDel, "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        botones.add(btnGuardar); botones.add(btnModificar); botones.add(btnEliminar);
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private void refrescarTablaEmpleados() {
        modEmpleados.setRowCount(0);
        for (int i = 0; i < clinica.getNumEmpleados(); i++) {
            Empleado e = clinica.getEmpleados()[i];
            modEmpleados.addRow(new Object[]{e.getDni(), e.getNombres(), e.getApellidos(), e.getUsuario(), e.obtenerRol()});
        }
    }

    private JPanel crearPanelServicios() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Datos del Servicio Veterinario"));

        JTextField txtCod = new JTextField();
        JTextField txtNom = new JTextField();
        JTextField txtPrecio = new JTextField();
        JTextField txtDur = new JTextField();

        form.add(new JLabel("Código:")); form.add(txtCod);
        form.add(new JLabel("Nombre:")); form.add(txtNom);
        form.add(new JLabel("Precio Base (S/):")); form.add(txtPrecio);
        form.add(new JLabel("Duración (min):")); form.add(txtDur);

        modServicios = new DefaultTableModel(new String[]{"Código", "Nombre", "Precio Base", "Duración (min)"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modServicios);
        refrescarTablaServicios();

        JPanel botones = new JPanel();
        JButton btnAdd = new JButton("Registrar Servicio");
        JButton btnMod = new JButton("Modificar Nombre/Precio/Duración");
        JButton btnDel = new JButton("Eliminar");

        btnAdd.addActionListener(e -> {
            try {
                String cod = txtCod.getText().trim();
                String nom = txtNom.getText().trim();
                double pre = Double.parseDouble(txtPrecio.getText().trim());
                int dur = Integer.parseInt(txtDur.getText().trim());
                if (cod.isEmpty() || nom.isEmpty() || pre <= 0 || dur <= 0) {
                    JOptionPane.showMessageDialog(this, "Complete datos válidos.");
                    return;
                }
                String res = clinica.registrarServicio(new Servicio(cod, nom, pre, dur));
                if (res.equals("OK")) {
                    refrescarTablaServicios();
                    JOptionPane.showMessageDialog(this, "Servicio registrado.");
                } else {
                    JOptionPane.showMessageDialog(this, res, "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Precio y duración deben ser numéricos.");
            }
        });

        btnMod.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) { JOptionPane.showMessageDialog(this, "Seleccione un servicio."); return; }
            try {
                Servicio s = clinica.getServicios()[fila];
                if (!txtNom.getText().trim().isEmpty()) s.setNombre(txtNom.getText().trim());
                if (!txtPrecio.getText().trim().isEmpty()) {
                    double nuevoPrecio = Double.parseDouble(txtPrecio.getText().trim());
                    if (nuevoPrecio <= 0) { JOptionPane.showMessageDialog(this, "El precio debe ser mayor a 0."); return; }
                    s.setPrecioBase(nuevoPrecio);
                }
                if (!txtDur.getText().trim().isEmpty()) {
                    int nuevaDur = Integer.parseInt(txtDur.getText().trim());
                    if (nuevaDur <= 0) { JOptionPane.showMessageDialog(this, "La duración debe ser mayor a 0."); return; }
                    s.setDuracionEstimada(nuevaDur);
                }
                refrescarTablaServicios();
                JOptionPane.showMessageDialog(this, "Servicio actualizado.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Precio o duración inválidos.");
            }
        });

        btnDel.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) { JOptionPane.showMessageDialog(this, "Seleccione un servicio."); return; }
            if (JOptionPane.showConfirmDialog(this, "¿Eliminar el servicio seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            clinica.eliminarServicio(fila);
            refrescarTablaServicios();
            actualizarCombosRecepcionista();
        });

        botones.add(btnAdd); botones.add(btnMod); botones.add(btnDel);
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private void refrescarTablaServicios() {
        modServicios.setRowCount(0);
        for (int i = 0; i < clinica.getNumServicios(); i++) {
            Servicio s = clinica.getServicios()[i];
            modServicios.addRow(new Object[]{s.getCodigo(), s.getNombre(), "S/ " + s.getPrecioBase(), s.getDuracionEstimada()});
        }
    }

    private JPanel crearPanelMedicamentos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Inventario de Medicamentos"));

        JTextField txtCod = new JTextField();
        JTextField txtNom = new JTextField();
        JTextField txtStock = new JTextField();
        JTextField txtPrecio = new JTextField();
        JTextField txtVenc = new JTextField("2027-12-31");

        form.add(new JLabel("Código:")); form.add(txtCod);
        form.add(new JLabel("Nombre:")); form.add(txtNom);
        form.add(new JLabel("Stock:")); form.add(txtStock);
        form.add(new JLabel("Precio Unitario (S/):")); form.add(txtPrecio);
        form.add(new JLabel("Vencimiento (YYYY-MM-DD):")); form.add(txtVenc);

        modMedicamentos = new DefaultTableModel(new String[]{"Código", "Nombre", "Stock", "Precio", "Vencimiento", "Estado"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modMedicamentos);
        refrescarTablaMedicamentos();

        JButton btnAdd = new JButton("Registrar Medicamento");
        btnAdd.addActionListener(e -> {
            try {
                String cod = txtCod.getText().trim();
                String nom = txtNom.getText().trim();
                int st = Integer.parseInt(txtStock.getText().trim());
                double pr = Double.parseDouble(txtPrecio.getText().trim());
                String fv = txtVenc.getText().trim();
                if (cod.isEmpty() || nom.isEmpty() || st < 0 || pr <= 0) {
                    JOptionPane.showMessageDialog(this, "Verifique los datos: el stock no puede ser negativo y el precio debe ser mayor a 0.");
                    return;
                }
                try {
                    LocalDate.parse(fv);
                } catch (Exception exFecha) {
                    JOptionPane.showMessageDialog(this, "Fecha de vencimiento inválida. Use el formato YYYY-MM-DD.");
                    return;
                }
                String res = clinica.registrarMedicamento(new Medicamento(cod, nom, st, pr, fv));
                if (res.equals("OK")) {
                    refrescarTablaMedicamentos();
                    JOptionPane.showMessageDialog(this, "Medicamento registrado.");
                } else {
                    JOptionPane.showMessageDialog(this, res, "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Stock y precio deben ser numéricos.");
            }
        });

        JButton btnDelMed = new JButton("Eliminar Seleccionado");
        btnDelMed.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) { JOptionPane.showMessageDialog(this, "Seleccione un medicamento de la tabla."); return; }
            if (JOptionPane.showConfirmDialog(this, "¿Eliminar el medicamento seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            String resDel = clinica.eliminarMedicamento(fila);
            refrescarTablaMedicamentos();
            if (resDel.equals("OK")) {
                JOptionPane.showMessageDialog(this, "Medicamento eliminado.");
            } else {
                JOptionPane.showMessageDialog(this, resDel, "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel sur = new JPanel();
        sur.add(btnAdd);
        sur.add(btnDelMed);
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }

    private void refrescarTablaMedicamentos() {
        if (modMedicamentos == null) return;
        modMedicamentos.setRowCount(0);
        String hoy = LocalDate.now().toString();
        for (int i = 0; i < clinica.getNumMedicamentos(); i++) {
            Medicamento m = clinica.getMedicamentos()[i];
            String estado = m.estaVencido(hoy) ? "VENCIDO" : "Vigente";
            modMedicamentos.addRow(new Object[]{m.getCodigo(), m.getNombre(), m.getStock(), "S/ " + m.getPrecioUnitario(), m.getFechaVencimiento(), estado});
        }
    }

    private JPanel crearPanelReportes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel top = new JPanel();
        JComboBox<String> cbTipo = new JComboBox<>(new String[]{
            "1. Servicios más solicitados",
            "2. Reporte de ingresos por fecha",
            "3. Atenciones por veterinario",
            "4. Ranking de clientes frecuentes"
        });
        JButton btnGenerar = new JButton("Generar Reporte");
        top.add(new JLabel("Seleccione Reporte:"));
        top.add(cbTipo);
        top.add(btnGenerar);

        modReportes = new DefaultTableModel() {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modReportes);

        btnGenerar.addActionListener(e -> {
            // Uso polimórfico de la interfaz Reporte
            Reporte reporte;
            int idx = cbTipo.getSelectedIndex();
            if (idx == 0) reporte = new ReporteServicios();
            else if (idx == 1) reporte = new ReporteIngresos();
            else if (idx == 2) reporte = new ReporteVeterinarios();
            else reporte = new ReporteClientesFrecuentes();

            modReportes.setDataVector(reporte.generarDatos(clinica), reporte.obtenerColumnas());
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    // ==================== MÓDULOS RECEPCIONISTA ====================
    private JPanel crearPanelClientes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Datos del Cliente"));

        JTextField txtDni = new JTextField();
        JTextField txtNom = new JTextField();
        JTextField txtApe = new JTextField();
        JTextField txtTel = new JTextField();
        JTextField txtCor = new JTextField();
        JTextField txtDir = new JTextField();

        form.add(new JLabel("DNI:")); form.add(txtDni);
        form.add(new JLabel("Nombres:")); form.add(txtNom);
        form.add(new JLabel("Apellidos:")); form.add(txtApe);
        form.add(new JLabel("Teléfono:")); form.add(txtTel);
        form.add(new JLabel("Correo:")); form.add(txtCor);
        form.add(new JLabel("Dirección:")); form.add(txtDir);

        modClientes = new DefaultTableModel(new String[]{"DNI", "Nombre Completo", "Teléfono", "Correo", "Atenciones", "Categoría"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modClientes);
        refrescarTablaClientes();

        JPanel botones = new JPanel();
        JButton btnReg = new JButton("Registrar");
        JButton btnMod = new JButton("Modificar Seleccionado");
        JButton btnDel = new JButton("Eliminar");

        btnReg.addActionListener(e -> {
            String dni = txtDni.getText().trim(), nom = txtNom.getText().trim(), ape = txtApe.getText().trim();
            String tel = txtTel.getText().trim(), cor = txtCor.getText().trim(), dir = txtDir.getText().trim();
            if (dni.isEmpty() || nom.isEmpty() || ape.isEmpty() || tel.isEmpty() || cor.isEmpty() || dir.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.");
                return;
            }
            if (!dni.matches("\\d{8}")) {
                JOptionPane.showMessageDialog(this, "El DNI debe tener 8 dígitos numéricos.", "Validación", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!tel.matches("\\d{7,12}")) {
                JOptionPane.showMessageDialog(this, "El teléfono debe contener solo números (7 a 12 dígitos).", "Validación", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!cor.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                JOptionPane.showMessageDialog(this, "El correo electrónico no es válido.", "Validación", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String res = clinica.registrarCliente(new Cliente(dni, nom, ape, tel, cor, dir));
            if (res.equals("OK")) {
                refrescarTablaClientes();
                actualizarCombosRecepcionista();
                txtDni.setText(""); txtNom.setText(""); txtApe.setText(""); txtTel.setText(""); txtCor.setText(""); txtDir.setText("");
                JOptionPane.showMessageDialog(this, "Cliente registrado.");
            } else {
                JOptionPane.showMessageDialog(this, res, "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnMod.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) { JOptionPane.showMessageDialog(this, "Seleccione un cliente de la tabla."); return; }
            Cliente c = clinica.getClientes()[fila];
            if (!txtTel.getText().trim().isEmpty() && !txtTel.getText().trim().matches("\\d{7,12}")) {
                JOptionPane.showMessageDialog(this, "El teléfono debe contener solo números (7 a 12 dígitos).", "Validación", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!txtCor.getText().trim().isEmpty() && !txtCor.getText().trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                JOptionPane.showMessageDialog(this, "El correo electrónico no es válido.", "Validación", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!txtNom.getText().trim().isEmpty()) c.setNombres(txtNom.getText().trim());
            if (!txtApe.getText().trim().isEmpty()) c.setApellidos(txtApe.getText().trim());
            if (!txtTel.getText().trim().isEmpty()) c.setTelefono(txtTel.getText().trim());
            if (!txtCor.getText().trim().isEmpty()) c.setCorreo(txtCor.getText().trim());
            if (!txtDir.getText().trim().isEmpty()) c.setDireccion(txtDir.getText().trim());
            refrescarTablaClientes();
            actualizarCombosRecepcionista();
            JOptionPane.showMessageDialog(this, "Cliente actualizado.");
        });

        btnDel.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) { JOptionPane.showMessageDialog(this, "Seleccione un cliente de la tabla."); return; }
            if (JOptionPane.showConfirmDialog(this, "¿Eliminar al cliente seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            String resDel = clinica.eliminarCliente(fila);
            refrescarTablaClientes();
            actualizarCombosRecepcionista();
            if (!resDel.equals("OK")) {
                JOptionPane.showMessageDialog(this, resDel, "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        botones.add(btnReg); botones.add(btnMod); botones.add(btnDel);
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private void refrescarTablaClientes() {
        modClientes.setRowCount(0);
        for (int i = 0; i < clinica.getNumClientes(); i++) {
            Cliente c = clinica.getClientes()[i];
            modClientes.addRow(new Object[]{c.getDni(), c.getNombreCompleto(), c.getTelefono(), c.getCorreo(), c.getAtencionesFinalizadas(), c.obtenerRol()});
        }
    }

    private JPanel crearPanelMascotas() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Registro de Mascotas (Polimorfismo en Dosis)"));

        JTextField txtCod = new JTextField();
        JTextField txtNom = new JTextField();
        JComboBox<String> cbEspecie = new JComboBox<>(new String[]{"Perro", "Gato", "Ave"});
        JTextField txtRaza = new JTextField();
        JComboBox<String> cbSexo = new JComboBox<>(new String[]{"Macho", "Hembra"});
        JTextField txtNac = new JTextField("2024-01-01");
        JTextField txtPeso = new JTextField();
        cbMascotaDueno = new JComboBox<>();

        form.add(new JLabel("Código:")); form.add(txtCod);
        form.add(new JLabel("Nombre:")); form.add(txtNom);
        form.add(new JLabel("Especie:")); form.add(cbEspecie);
        form.add(new JLabel("Raza:")); form.add(txtRaza);
        form.add(new JLabel("Sexo:")); form.add(cbSexo);
        form.add(new JLabel("F. Nacimiento:")); form.add(txtNac);
        form.add(new JLabel("Peso (kg):")); form.add(txtPeso);
        form.add(new JLabel("Dueño (Cliente):")); form.add(cbMascotaDueno);

        modMascotas = new DefaultTableModel(new String[]{"Código", "Nombre", "Especie", "Raza", "Peso (kg)", "Dueño", "Dosis (Base 10mg)"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modMascotas);
        actualizarCombosRecepcionista();
        refrescarTablaMascotas();

        JButton btnReg = new JButton("Registrar Mascota");
        btnReg.addActionListener(e -> {
            try {
                String cod = txtCod.getText().trim(), nom = txtNom.getText().trim();
                String esp = (String) cbEspecie.getSelectedItem();
                String raza = txtRaza.getText().trim(), sexo = (String) cbSexo.getSelectedItem();
                String nac = txtNac.getText().trim();
                double peso = Double.parseDouble(txtPeso.getText().trim());
                Cliente dueno = (Cliente) cbMascotaDueno.getSelectedItem();

                if (cod.isEmpty() || nom.isEmpty() || dueno == null || peso <= 0) {
                    JOptionPane.showMessageDialog(this, "Verifique los campos obligatorios y el peso.");
                    return;
                }
                try {
                    LocalDate fn = LocalDate.parse(nac);
                    if (fn.isAfter(LocalDate.now())) {
                        JOptionPane.showMessageDialog(this, "La fecha de nacimiento no puede ser futura.", "Validación", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } catch (Exception exFecha) {
                    JOptionPane.showMessageDialog(this, "Fecha de nacimiento inválida. Use el formato YYYY-MM-DD.", "Validación", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Mascota m;
                if (esp.equals("Perro")) m = new Perro(cod, nom, raza, sexo, nac, peso, "Activo", dueno);
                else if (esp.equals("Gato")) m = new Gato(cod, nom, raza, sexo, nac, peso, "Activo", dueno);
                else m = new Ave(cod, nom, raza, sexo, nac, peso, "Activo", dueno);

                String res = clinica.registrarMascota(m);
                if (res.equals("OK")) {
                    refrescarTablaMascotas();
                    actualizarCombosRecepcionista();
                    txtCod.setText(""); txtNom.setText(""); txtRaza.setText(""); txtPeso.setText("");
                    JOptionPane.showMessageDialog(this, "Mascota registrada. Dosis sugerida: " + String.format("%.2f", m.calcularDosis(10)) + " mg");
                } else {
                    JOptionPane.showMessageDialog(this, res, "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "El peso debe ser numérico.");
            }
        });

        JPanel sur = new JPanel();
        sur.add(btnReg);
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }

    private void refrescarTablaMascotas() {
        modMascotas.setRowCount(0);
        for (int i = 0; i < clinica.getNumMascotas(); i++) {
            Mascota m = clinica.getMascotas()[i];
            modMascotas.addRow(new Object[]{
                m.getCodigo(), m.getNombre(), m.getEspecie(), m.getRaza(),
                m.getPeso(), m.getDueno().getNombreCompleto(),
                String.format("%.2f mg", m.calcularDosis(10.0))
            });
        }
    }

    private JPanel crearPanelCitas() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Programación de Citas"));

        cbCitaMascota = new JComboBox<>();
        cbCitaVet = new JComboBox<>();
        cbCitaServicio = new JComboBox<>();
        JTextField txtFecha = new JTextField(LocalDate.now().toString());
        JTextField txtHora = new JTextField("10");

        form.add(new JLabel("Mascota:")); form.add(cbCitaMascota);
        form.add(new JLabel("Veterinario:")); form.add(cbCitaVet);
        form.add(new JLabel("Servicio:")); form.add(cbCitaServicio);
        form.add(new JLabel("Fecha (YYYY-MM-DD):")); form.add(txtFecha);
        form.add(new JLabel("Hora inicio (8 a 19):")); form.add(txtHora);

        modCitas = new DefaultTableModel(new String[]{"N° Cita", "Mascota", "Veterinario", "Fecha", "Hora", "Servicio", "Estado"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modCitas);
        actualizarCombosRecepcionista();
        refrescarTablaCitas();

        JButton btnAgendar = new JButton("Registrar Cita");
        btnAgendar.addActionListener(e -> {
            try {
                Mascota m = (Mascota) cbCitaMascota.getSelectedItem();
                Veterinario v = (Veterinario) cbCitaVet.getSelectedItem();
                Servicio s = (Servicio) cbCitaServicio.getSelectedItem();
                String fecha = txtFecha.getText().trim();
                int hora = Integer.parseInt(txtHora.getText().trim());

                String res = clinica.registrarCita(m, v, fecha, hora, s);
                if (res.equals("OK")) {
                    refrescarTablaCitas();
                    JOptionPane.showMessageDialog(this, "Cita registrada con estado: Programada.");
                } else {
                    JOptionPane.showMessageDialog(this, res, "Cita Rechazada", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingrese una hora válida (número entero entre 8 y 19).");
            }
        });

        JPanel sur = new JPanel();
        sur.add(btnAgendar);
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);
        return panel;
    }

    private void actualizarCombosRecepcionista() {
        if (cbMascotaDueno != null) {
            cbMascotaDueno.removeAllItems();
            for (int i = 0; i < clinica.getNumClientes(); i++) cbMascotaDueno.addItem(clinica.getClientes()[i]);
        }
        if (cbCitaMascota != null) {
            cbCitaMascota.removeAllItems();
            for (int i = 0; i < clinica.getNumMascotas(); i++) cbCitaMascota.addItem(clinica.getMascotas()[i]);
        }
        if (cbCitaVet != null) {
            cbCitaVet.removeAllItems();
            for (int i = 0; i < clinica.getNumEmpleados(); i++) {
                if (clinica.getEmpleados()[i] instanceof Veterinario) {
                    cbCitaVet.addItem((Veterinario) clinica.getEmpleados()[i]);
                }
            }
        }
        if (cbCitaServicio != null) {
            cbCitaServicio.removeAllItems();
            for (int i = 0; i < clinica.getNumServicios(); i++) cbCitaServicio.addItem(clinica.getServicios()[i]);
        }
    }

    private void refrescarTablaCitas() {
        if (modCitas == null) return;
        modCitas.setRowCount(0);
        for (int i = 0; i < clinica.getNumCitas(); i++) {
            Cita c = clinica.getCitas()[i];
            modCitas.addRow(new Object[]{
                c.getNumeroCorrelativo(), c.getMascota().getNombre(), c.getVeterinario().getNombreCompleto(),
                c.getFecha(), c.getHora() + ":00", c.getServicio().getNombre(), c.getEstado()
            });
        }
    }

    // ==================== MÓDULOS VETERINARIO ====================
    private JPanel crearPanelAtenciones() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        modAtenciones = new DefaultTableModel(new String[]{"N° Cita", "Mascota", "Servicio", "Estado Actual", "Historial de Estados"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabla = new JTable(modAtenciones);
        refrescarTablaAtenciones();

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Registro de Atención Veterinaria"));
        JTextField txtDiag = new JTextField();
        JTextField txtObs = new JTextField();
        JTextField txtTrat = new JTextField();
        cbAtencionMed = new JComboBox<>();
        cbAtencionMed.addItem(null); // Opción sin medicamento
        for (int i = 0; i < clinica.getNumMedicamentos(); i++) {
            cbAtencionMed.addItem(clinica.getMedicamentos()[i]);
        }
        JTextField txtCantMed = new JTextField("0");

        form.add(new JLabel("Diagnóstico:")); form.add(txtDiag);
        form.add(new JLabel("Observaciones:")); form.add(txtObs);
        form.add(new JLabel("Tratamiento:")); form.add(txtTrat);
        form.add(new JLabel("Medicamento (Opcional):")); form.add(cbAtencionMed);
        form.add(new JLabel("Cantidad Medicamento:")); form.add(txtCantMed);

        JPanel botones = new JPanel();
        JButton btnIniciar = new JButton("1. Iniciar Atención");
        JButton btnFinalizar = new JButton("2. Finalizar y Emitir Comprobante");
        JButton btnCancelar = new JButton("Cancelar Cita");

        btnIniciar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) { JOptionPane.showMessageDialog(this, "Seleccione una cita de la tabla."); return; }
            AtencionVeterinaria at = clinica.buscarAtencionPorCita((Integer) modAtenciones.getValueAt(fila, 0));
            if (at.getEstado().equals("Finalizada") || at.getEstado().equals("Cancelada")) {
                JOptionPane.showMessageDialog(this, "No se puede modificar una atención finalizada o cancelada.", "Bloqueado", JOptionPane.ERROR_MESSAGE);
                return;
            }
            at.cambiarEstado("En Atención");
            refrescarTablaAtenciones();
            JOptionPane.showMessageDialog(this, "Atención iniciada. Dosis sugerida para " + at.getCita().getMascota().getNombre()
                    + ": " + String.format("%.2f mg", at.getCita().getMascota().calcularDosis(10.0)));
        });

        btnFinalizar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) { JOptionPane.showMessageDialog(this, "Seleccione una atención de la tabla."); return; }
            AtencionVeterinaria at = clinica.buscarAtencionPorCita((Integer) modAtenciones.getValueAt(fila, 0));

            if (at.getEstado().equals("Finalizada") || at.getEstado().equals("Cancelada")) {
                JOptionPane.showMessageDialog(this, "Esta atención ya fue finalizada o cancelada y no puede modificarse.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String diag = txtDiag.getText().trim();
            String obs = txtObs.getText().trim();
            String trat = txtTrat.getText().trim();
            if (diag.isEmpty() || trat.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Debe ingresar diagnóstico y tratamiento.");
                return;
            }

            Medicamento med = (Medicamento) cbAtencionMed.getSelectedItem();
            int cant = 0;
            if (med != null) {
                try {
                    cant = Integer.parseInt(txtCantMed.getText().trim());
                    if (cant <= 0) {
                        JOptionPane.showMessageDialog(this, "La cantidad de medicamento debe ser mayor a 0.");
                        return;
                    }
                    if (med.estaVencido(LocalDate.now().toString())) {
                        JOptionPane.showMessageDialog(this, "Error: No se puede usar un medicamento vencido (" + med.getFechaVencimiento() + ").", "Validación", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    if (med.getStock() < cant) {
                        JOptionPane.showMessageDialog(this, "Error: Stock insuficiente. Disponible: " + med.getStock(), "Validación", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Cantidad inválida.");
                    return;
                }
            }

            // Selección de Boleta o Factura (RF08)
            String[] opciones = {"Boleta", "Factura"};
            int tipo = JOptionPane.showOptionDialog(this, "Seleccione el tipo de comprobante a emitir:",
                    "Facturación Automática", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);

            if (tipo == -1) return;
            boolean esFactura = (tipo == 1);
            String ruc = "", razon = "";
            if (esFactura) {
                ruc = JOptionPane.showInputDialog(this, "Ingrese RUC del cliente:");
                razon = JOptionPane.showInputDialog(this, "Ingrese Razón Social:");
                if (ruc == null || ruc.trim().isEmpty() || razon == null || razon.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "RUC y Razón Social son obligatorios para Factura.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                ruc = ruc.trim(); razon = razon.trim();
                if (!ruc.matches("\\d{11}")) {
                    JOptionPane.showMessageDialog(this, "El RUC debe tener 11 dígitos numéricos.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            Comprobante comp = clinica.finalizarYFacturar(at, diag, obs, trat, med, cant, esFactura, ruc, razon);
            if (comp == null) {
                JOptionPane.showMessageDialog(this, "No se pudo finalizar la atención (estado no válido, medicamento vencido, sin stock o límite alcanzado).", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            refrescarTablaAtenciones();
            refrescarTablaMedicamentos();
            cbAtencionMed.repaint();
            txtDiag.setText(""); txtObs.setText(""); txtTrat.setText(""); txtCantMed.setText("0"); cbAtencionMed.setSelectedIndex(0);

            JTextArea area = new JTextArea(comp.generarDetalleComprobante());
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Comprobante Generado", JOptionPane.INFORMATION_MESSAGE);
        });

        btnCancelar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) { JOptionPane.showMessageDialog(this, "Seleccione una cita de la tabla."); return; }
            AtencionVeterinaria at = clinica.buscarAtencionPorCita((Integer) modAtenciones.getValueAt(fila, 0));
            if (at.getEstado().equals("Finalizada")) {
                JOptionPane.showMessageDialog(this, "No se puede cancelar una atención ya finalizada.");
                return;
            }
            if (at.getEstado().equals("Cancelada")) {
                JOptionPane.showMessageDialog(this, "La cita ya está cancelada.");
                return;
            }
            at.cambiarEstado("Cancelada");
            refrescarTablaAtenciones();
        });

        botones.add(btnIniciar); botones.add(btnFinalizar); botones.add(btnCancelar);
        JScrollPane spAtenciones = new JScrollPane(tabla);
        spAtenciones.setPreferredSize(new Dimension(900, 190));
        panel.add(spAtenciones, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private void refrescarTablaAtenciones() {
        modAtenciones.setRowCount(0);
        for (int i = 0; i < clinica.getNumAtenciones(); i++) {
            AtencionVeterinaria at = clinica.getAtenciones()[i];
            // RF11: cada veterinario ve solo sus propias atenciones
            if (!at.getCita().getVeterinario().getDni().equals(usuarioActual.getDni())) continue;
            modAtenciones.addRow(new Object[]{
                at.getCita().getNumeroCorrelativo(),
                at.getCita().getMascota().getNombre() + " (" + at.getCita().getMascota().getEspecie() + ")",
                at.getCita().getServicio().getNombre(),
                at.getEstado(),
                at.getHistorialEstados()
            });
        }
    }

    private JPanel crearPanelConsultaVet() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));

        DefaultTableModel modDosis = new DefaultTableModel(new String[]{"Código", "Mascota", "Especie", "Peso (kg)", "Dosis Polimórfica (Base 10mg)"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (int i = 0; i < clinica.getNumMascotas(); i++) {
            Mascota m = clinica.getMascotas()[i];
            modDosis.addRow(new Object[]{m.getCodigo(), m.getNombre(), m.getEspecie(), m.getPeso(), String.format("%.2f mg", m.calcularDosis(10))});
        }

        modMedicamentos = new DefaultTableModel(new String[]{"Código", "Nombre", "Stock", "Precio", "Vencimiento", "Estado"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        refrescarTablaMedicamentos();

        JScrollPane sp1 = new JScrollPane(new JTable(modDosis));
        sp1.setBorder(BorderFactory.createTitledBorder("Cálculo de Dosis por Especie"));
        JScrollPane sp2 = new JScrollPane(new JTable(modMedicamentos));
        sp2.setBorder(BorderFactory.createTitledBorder("Medicamentos Disponibles"));

        panel.add(sp1);
        panel.add(sp2);
        return panel;
    }
}
