package patitasfelices;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Clinica clinica = new Clinica();
            new LoginFrame(clinica).setVisible(true);
        });
    }
}
