package patitasfelices;

public abstract class Comprobante {
    private int numeroCorrelativo;
    private AtencionVeterinaria atencion;
    private String fecha;
    private double costoServicio;
    private double costoMedicamentos;
    private double descuento;
    private double subtotal;
    private double igv;
    private double total;

    public Comprobante(int numeroCorrelativo, AtencionVeterinaria atencion, String fecha) {
        this.numeroCorrelativo = numeroCorrelativo;
        this.atencion = atencion;
        this.fecha = fecha;
        calcularMontos();
    }

    private void calcularMontos() {
        Cita cita = atencion.getCita();
        Cliente cliente = cita.getMascota().getDueno();

        this.costoServicio = cita.getServicio().getPrecioBase();
        if (atencion.getMedicamento() != null && atencion.getCantidadMedicamento() > 0) {
            this.costoMedicamentos = atencion.getMedicamento().getPrecioUnitario() * atencion.getCantidadMedicamento();
        } else {
            this.costoMedicamentos = 0.0;
        }

        // Descuento aplicado mediante polimorfismo según categoría del cliente
        this.descuento = cliente.calcularDescuento(this.costoServicio);
        this.subtotal = (this.costoServicio - this.descuento) + this.costoMedicamentos;
        this.igv = this.subtotal * 0.18;
        this.total = this.subtotal + this.igv;
    }

    public abstract String generarDetalleComprobante();

    protected String obtenerCuerpoComun() {
        Cita cita = atencion.getCita();
        String medTexto = (atencion.getMedicamento() != null)
                ? atencion.getMedicamento().getNombre() + " x" + atencion.getCantidadMedicamento() + " = S/ " + String.format("%.2f", costoMedicamentos)
                : "Ninguno = S/ 0.00";

        return "Fecha: " + fecha + "\n"
             + "Cliente: " + cita.getMascota().getDueno().getNombreCompleto() + " (" + cita.getMascota().getDueno().obtenerRol() + ")\n"
             + "Mascota: " + cita.getMascota().getNombre() + "\n"
             + "------------------------------------------\n"
             + "Servicio (" + cita.getServicio().getNombre() + "): S/ " + String.format("%.2f", costoServicio) + "\n"
             + "Medicamentos (" + medTexto + ")\n"
             + (descuento > 0 ? "Descuento Cliente Frecuente: -S/ " + String.format("%.2f", descuento) + "\n" : "")
             + "------------------------------------------\n"
             + "Subtotal: S/ " + String.format("%.2f", subtotal) + "\n"
             + "IGV (18%): S/ " + String.format("%.2f", igv) + "\n"
             + "TOTAL A PAGAR: S/ " + String.format("%.2f", total) + "\n";
    }

    public int getNumeroCorrelativo() { return numeroCorrelativo; }
    public AtencionVeterinaria getAtencion() { return atencion; }
    public String getFecha() { return fecha; }
    public double getSubtotal() { return subtotal; }
    public double getIgv() { return igv; }
    public double getTotal() { return total; }
}
