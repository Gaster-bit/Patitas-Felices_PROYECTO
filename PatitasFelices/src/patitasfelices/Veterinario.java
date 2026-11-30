package patitasfelices;

public class Veterinario extends Empleado {
    public Veterinario(String dni, String nombres, String apellidos, String usuario, String contrasena) {
        super(dni, nombres, apellidos, usuario, contrasena);
    }

    @Override
    public String obtenerRol() {
        return "Veterinario";
    }
}
