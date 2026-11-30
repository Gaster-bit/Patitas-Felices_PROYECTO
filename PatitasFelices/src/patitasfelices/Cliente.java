package patitasfelices;

public class Cliente extends Persona {
    private String telefono;
    private String correo;
    private String direccion;
    private int atencionesFinalizadas;

    public Cliente(String dni, String nombres, String apellidos, String telefono, String correo, String direccion) {
        super(dni, nombres, apellidos);
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
        this.atencionesFinalizadas = 0;
    }

    public boolean esClienteFrecuente() {
        return atencionesFinalizadas >= 5;
    }

    public void incrementarAtenciones() {
        this.atencionesFinalizadas++;
    }

    @Override
    public String obtenerRol() {
        return esClienteFrecuente() ? "Cliente Frecuente" : "Cliente Regular";
    }

    // Polimorfismo: descuento del 15% si tiene 5 o más atenciones finalizadas
    @Override
    public double calcularDescuento(double montoServicio) {
        if (esClienteFrecuente()) {
            return montoServicio * 0.15;
        }
        return 0.0;
    }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public int getAtencionesFinalizadas() { return atencionesFinalizadas; }
    public void setAtencionesFinalizadas(int atencionesFinalizadas) { this.atencionesFinalizadas = atencionesFinalizadas; }

    @Override
    public String toString() {
        return getDni() + " - " + getNombreCompleto() + " (" + obtenerRol() + ")";
    }
}
