package patitasfelices;

public abstract class Persona {
    private String dni;
    private String nombres;
    private String apellidos;

    public Persona(String dni, String nombres, String apellidos) {
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
    }

    // Métodos abstractos para aplicar polimorfismo
    public abstract String obtenerRol();
    public abstract double calcularDescuento(double montoServicio);

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
}
