package patitasfelices;

public class AtencionVeterinaria {
    private Cita cita;
    private String diagnostico;
    private String observaciones;
    private String tratamiento;
    private Medicamento medicamento;
    private int cantidadMedicamento;
    private String estado;
    private String historialEstados;

    public AtencionVeterinaria(Cita cita) {
        this.cita = cita;
        this.diagnostico = "";
        this.observaciones = "";
        this.tratamiento = "";
        this.medicamento = null;
        this.cantidadMedicamento = 0;
        this.estado = cita.getEstado();
        this.historialEstados = this.estado;
    }

    public void cambiarEstado(String nuevoEstado) {
        if (!this.estado.equals(nuevoEstado)) {
            this.estado = nuevoEstado;
            this.cita.setEstado(nuevoEstado);
            this.historialEstados += " -> " + nuevoEstado;
        }
    }

    public Cita getCita() { return cita; }
    public String getDiagnostico() { return diagnostico; }
    public void setDiagnostico(String diagnostico) { this.diagnostico = diagnostico; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getTratamiento() { return tratamiento; }
    public void setTratamiento(String tratamiento) { this.tratamiento = tratamiento; }

    public Medicamento getMedicamento() { return medicamento; }
    public void setMedicamento(Medicamento medicamento) { this.medicamento = medicamento; }

    public int getCantidadMedicamento() { return cantidadMedicamento; }
    public void setCantidadMedicamento(int cantidadMedicamento) { this.cantidadMedicamento = cantidadMedicamento; }

    public String getEstado() { return estado; }
    public String getHistorialEstados() { return historialEstados; }
}
