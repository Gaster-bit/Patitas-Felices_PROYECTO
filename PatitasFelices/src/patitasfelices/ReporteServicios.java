package patitasfelices;

public class ReporteServicios implements Reporte {
    @Override
    public String[] obtenerColumnas() {
        return new String[]{"Código", "Servicio", "Precio Base", "Atenciones Realizadas"};
    }

    @Override
    public String[][] generarDatos(Clinica clinica) {
        int n = clinica.getNumServicios();
        String[][] filas = new String[n][4];
        Servicio[] servicios = clinica.getServicios();
        AtencionVeterinaria[] atenciones = clinica.getAtenciones();
        int numAtenciones = clinica.getNumAtenciones();

        for (int i = 0; i < n; i++) {
            int contador = 0;
            for (int j = 0; j < numAtenciones; j++) {
                if (atenciones[j].getEstado().equals("Finalizada") &&
                    atenciones[j].getCita().getServicio().getCodigo().equals(servicios[i].getCodigo())) {
                    contador++;
                }
            }
            filas[i][0] = servicios[i].getCodigo();
            filas[i][1] = servicios[i].getNombre();
            filas[i][2] = "S/ " + String.format("%.2f", servicios[i].getPrecioBase());
            filas[i][3] = String.valueOf(contador);
        }
        // Ordenar de más a menos solicitado (burbuja)
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (Integer.parseInt(filas[j][3]) < Integer.parseInt(filas[j + 1][3])) {
                    String[] temp = filas[j];
                    filas[j] = filas[j + 1];
                    filas[j + 1] = temp;
                }
            }
        }
        return filas;
    }
}
