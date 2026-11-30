package patitasfelices;

import java.awt.*;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private Clinica clinica;
    private JTextField txtUsuario;
    private JPasswordField txtContrasena;

    public LoginFrame(Clinica clinica) {
        this.clinica = clinica;
        setTitle("Clínica Veterinaria Patitas Felices - Login");
        setSize(400, 260);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel lblTitulo = new JLabel("CLÍNICA VETERINARIA PATITAS FELICES", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 15));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new GridLayout(3, 2, 10, 10));
        panelCentro.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        panelCentro.add(new JLabel("Usuario:"));
        txtUsuario = new JTextField();
        panelCentro.add(txtUsuario);

        panelCentro.add(new JLabel("Contraseña:"));
        txtContrasena = new JPasswordField();
        panelCentro.add(txtContrasena);

        panelCentro.add(new JLabel("Usuarios demo:"));
        panelCentro.add(new JLabel("admin / recep / vet (clave: 123)"));
        add(panelCentro, BorderLayout.CENTER);

        JButton btnIngresar = new JButton("Iniciar Sesión");
        btnIngresar.addActionListener(e -> ingresar());
        JPanel panelSur = new JPanel();
        panelSur.add(btnIngresar);
        add(panelSur, BorderLayout.SOUTH);
    }

    private void ingresar() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtContrasena.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese usuario y contraseña.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Empleado emp = clinica.autenticar(user, pass);
        if (emp == null) {
            JOptionPane.showMessageDialog(this, "Credenciales incorrectas.", "Error de acceso", JOptionPane.ERROR_MESSAGE);
        } else {
            new MenuPrincipalFrame(clinica, emp).setVisible(true);
            this.dispose();
        }
    }
}
