package patitasfelices;

public class Cita {
    private int numeroCorrelativo;
    private Mascota mascota;
    private Veterinario veterinario;
    private String fecha; // Formato YYYY-MM-DD
    private int hora;     // Hora entera de 8 a 20
    private Servicio servicio;
    private String estado; // Programada, En Atención, Finalizada, Cancelada

    public Cita(int numeroCorrelativo, Mascota mascota, Veterinario veterinario,
                String fecha, int hora, Servicio servicio) {
        this.numeroCorrelativo = numeroCorrelativo;
        this.mascota = mascota;
        this.veterinario = veterinario;
        this.fecha = fecha;
        this.hora = hora;
        this.servicio = servicio;
        this.estado = "Programada";
    }

    public int getNumeroCorrelativo() { return numeroCorrelativo; }
    public Mascota getMascota() { return mascota; }
    public Veterinario getVeterinario() { return veterinario; }
    public String getFecha() { return fecha; }
    public int getHora() { return hora; }
    public Servicio getServicio() { return servicio; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return "Cita #" + numeroCorrelativo + " | " + mascota.getNombre() + " | " + fecha + " " + hora + ":00 (" + estado + ")";
    }
}
