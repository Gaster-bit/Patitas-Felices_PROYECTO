package patitasfelices;

public class Servicio {
    private String codigo;
    private String nombre;
    private double precioBase;
    private int duracionEstimada; // en minutos

    public Servicio(String codigo, String nombre, double precioBase, int duracionEstimada) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioBase = precioBase;
        this.duracionEstimada = duracionEstimada;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getPrecioBase() { return precioBase; }
    public void setPrecioBase(double precioBase) { this.precioBase = precioBase; }

    public int getDuracionEstimada() { return duracionEstimada; }
    public void setDuracionEstimada(int duracionEstimada) { this.duracionEstimada = duracionEstimada; }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (S/ " + String.format("%.2f", precioBase) + ")";
    }
}
