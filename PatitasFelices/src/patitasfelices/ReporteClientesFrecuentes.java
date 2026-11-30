package patitasfelices;

public class ReporteClientesFrecuentes implements Reporte {
    @Override
    public String[] obtenerColumnas() {
        return new String[]{"DNI", "Cliente", "Categoría", "Atenciones Finalizadas"};
    }

    @Override
    public String[][] generarDatos(Clinica clinica) {
        int n = clinica.getNumClientes();
        Cliente[] copia = new Cliente[n];
        for (int i = 0; i < n; i++) {
            copia[i] = clinica.getClientes()[i];
        }

        // Ordenamiento burbuja simple de mayor a menor cantidad de atenciones
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (copia[j].getAtencionesFinalizadas() < copia[j + 1].getAtencionesFinalizadas()) {
                    Cliente temp = copia[j];
                    copia[j] = copia[j + 1];
                    copia[j + 1] = temp;
                }
            }
        }

        String[][] filas = new String[n][4];
        for (int i = 0; i < n; i++) {
            filas[i][0] = copia[i].getDni();
            filas[i][1] = copia[i].getNombreCompleto();
            filas[i][2] = copia[i].obtenerRol();
            filas[i][3] = String.valueOf(copia[i].getAtencionesFinalizadas());
        }
        return filas;
    }
}
