package patitasfelices;

public class Factura extends Comprobante {
    private String ruc;
    private String razonSocial;

    public Factura(int numeroCorrelativo, AtencionVeterinaria atencion, String fecha, String ruc, String razonSocial) {
        super(numeroCorrelativo, atencion, fecha);
        this.ruc = ruc;
        this.razonSocial = razonSocial;
    }

    @Override
    public String generarDetalleComprobante() {
        return "=== FACTURA ELECTRÓNICA N° F001-" + String.format("%04d", getNumeroCorrelativo()) + " ===\n"
             + "RUC: " + ruc + "\n"
             + "Razón Social: " + razonSocial + "\n"
             + obtenerCuerpoComun();
    }
}
