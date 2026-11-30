package patitasfelices;

public class ReporteIngresos implements Reporte {
    @Override
    public String[] obtenerColumnas() {
        return new String[]{"Fecha", "Cantidad Comprobantes", "Total Ingresado (S/)"};
    }

    @Override
    public String[][] generarDatos(Clinica clinica) {
        Comprobante[] comp = clinica.getComprobantes();
        int n = clinica.getNumComprobantes();
        String[] fechasUnicas = new String[n];
        int numFechas = 0;

        for (int i = 0; i < n; i++) {
            String f = comp[i].getFecha();
            boolean existe = false;
            for (int j = 0; j < numFechas; j++) {
                if (fechasUnicas[j].equals(f)) {
                    existe = true;
                    break;
                }
            }
            if (!existe) {
                fechasUnicas[numFechas++] = f;
            }
        }

        String[][] filas = new String[numFechas][3];
        for (int i = 0; i < numFechas; i++) {
            int cant = 0;
            double suma = 0;
            for (int j = 0; j < n; j++) {
                if (comp[j].getFecha().equals(fechasUnicas[i])) {
                    cant++;
                    suma += comp[j].getTotal();
                }
            }
            filas[i][0] = fechasUnicas[i];
            filas[i][1] = String.valueOf(cant);
            filas[i][2] = "S/ " + String.format("%.2f", suma);
        }
        return filas;
    }
}
