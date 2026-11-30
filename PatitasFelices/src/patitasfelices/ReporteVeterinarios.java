package patitasfelices;

public class ReporteVeterinarios implements Reporte {
    @Override
    public String[] obtenerColumnas() {
        return new String[]{"DNI", "Veterinario", "Atenciones Finalizadas"};
    }

    @Override
    public String[][] generarDatos(Clinica clinica) {
        Empleado[] empleados = clinica.getEmpleados();
        int nEmp = clinica.getNumEmpleados();
        Veterinario[] vets = new Veterinario[nEmp];
        int nVets = 0;

        for (int i = 0; i < nEmp; i++) {
            if (empleados[i] instanceof Veterinario) {
                vets[nVets++] = (Veterinario) empleados[i];
            }
        }

        AtencionVeterinaria[] atenciones = clinica.getAtenciones();
        int nAt = clinica.getNumAtenciones();
        String[][] filas = new String[nVets][3];

        for (int i = 0; i < nVets; i++) {
            int cont = 0;
            for (int j = 0; j < nAt; j++) {
                if (atenciones[j].getEstado().equals("Finalizada") &&
                    atenciones[j].getCita().getVeterinario().getDni().equals(vets[i].getDni())) {
                    cont++;
                }
            }
            filas[i][0] = vets[i].getDni();
            filas[i][1] = vets[i].getNombreCompleto();
            filas[i][2] = String.valueOf(cont);
        }
        return filas;
    }
}
