package patitasfelices;

public interface Reporte {
    String[] obtenerColumnas();
    String[][] generarDatos(Clinica clinica);
}
