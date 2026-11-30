package patitasfelices;

public class Recepcionista extends Empleado {
    public Recepcionista(String dni, String nombres, String apellidos, String usuario, String contrasena) {
        super(dni, nombres, apellidos, usuario, contrasena);
    }

    @Override
    public String obtenerRol() {
        return "Recepcionista";
    }
}
