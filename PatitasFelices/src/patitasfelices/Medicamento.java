package patitasfelices;

public class Medicamento {
    private String codigo;
    private String nombre;
    private int stock;
    private double precioUnitario;
    private String fechaVencimiento; // Formato YYYY-MM-DD

    public Medicamento(String codigo, String nombre, int stock, double precioUnitario, String fechaVencimiento) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.stock = stock;
        this.precioUnitario = precioUnitario;
        this.fechaVencimiento = fechaVencimiento;
    }

    public boolean estaVencido(String fechaActual) {
        // Como el formato es YYYY-MM-DD, compareTo permite comparar fechas directamente
        return fechaVencimiento.compareTo(fechaActual) < 0;
    }

    public void descontarStock(int cantidad) {
        this.stock -= cantidad;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }

    public String getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(String fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (Stock: " + stock + " | S/ " + precioUnitario + ")";
    }
}
