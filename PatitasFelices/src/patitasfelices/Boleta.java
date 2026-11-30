package patitasfelices;

public class Boleta extends Comprobante {
    public Boleta(int numeroCorrelativo, AtencionVeterinaria atencion, String fecha) {
        super(numeroCorrelativo, atencion, fecha);
    }

    @Override
    public String generarDetalleComprobante() {
        return "=== BOLETA DE VENTA N° B001-" + String.format("%04d", getNumeroCorrelativo()) + " ===\n"
             + "DNI Cliente: " + getAtencion().getCita().getMascota().getDueno().getDni() + "\n"
             + obtenerCuerpoComun();
    }
}
