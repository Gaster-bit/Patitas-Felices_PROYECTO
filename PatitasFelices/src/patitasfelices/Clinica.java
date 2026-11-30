package patitasfelices;

import java.time.LocalDate;

public class Clinica {
    private Empleado[] empleados = new Empleado[50];
    private int numEmpleados = 0;

    private Cliente[] clientes = new Cliente[100];
    private int numClientes = 0;

    private Mascota[] mascotas = new Mascota[100];
    private int numMascotas = 0;

    private Servicio[] servicios = new Servicio[30];
    private int numServicios = 0;

    private Medicamento[] medicamentos = new Medicamento[50];
    private int numMedicamentos = 0;

    private Cita[] citas = new Cita[100];
    private int numCitas = 0;
    private int correlativoCita = 1;

    private AtencionVeterinaria[] atenciones = new AtencionVeterinaria[100];
    private int numAtenciones = 0;

    private Comprobante[] comprobantes = new Comprobante[100];
    private int numComprobantes = 0;
    private int correlativoComprobante = 1;

    public Clinica() {
        cargarDatosIniciales();
    }

    private void cargarDatosIniciales() {
        // Usuarios de prueba para los 3 roles
        registrarEmpleado(new Administrador("11111111", "Carlos", "Mendoza", "admin", "123"));
        registrarEmpleado(new Recepcionista("22222222", "Lucía", "Torres", "recep", "123"));
        registrarEmpleado(new Veterinario("33333333", "Dr. Andrés", "Salazar", "vet", "123"));

        // Servicios iniciales
        registrarServicio(new Servicio("S01", "Consulta Médica", 50.0, 30));
        registrarServicio(new Servicio("S02", "Vacunación", 65.0, 20));
        registrarServicio(new Servicio("S03", "Baño", 35.0, 45));
        registrarServicio(new Servicio("S04", "Peluquería", 45.0, 60));
        registrarServicio(new Servicio("S05", "Hospitalización", 120.0, 120));
        registrarServicio(new Servicio("S06", "Cirugía Menor", 250.0, 90));

        // Medicamentos iniciales (incluye uno vencido para validar RF07)
        registrarMedicamento(new Medicamento("M01", "Antibiótico Amoxicilina", 20, 25.0, "2027-12-31"));
        registrarMedicamento(new Medicamento("M02", "Antiparasitario Total", 15, 18.0, "2027-06-30"));
        registrarMedicamento(new Medicamento("M03", "Jarabe Vencido Prueba", 10, 12.0, "2025-01-10"));

        // Cliente de prueba con 4 atenciones (al finalizar 1 más pasa a Cliente Frecuente)
        Cliente c1 = new Cliente("44444444", "María", "Gómez", "987654321", "maria@mail.com", "Av. Javier Prado 123");
        c1.setAtencionesFinalizadas(4);
        registrarCliente(c1);

        // Mascota de prueba
        registrarMascota(new Perro("P001", "Max", "Labrador", "Macho", "2023-05-10", 22.5, "Activo", c1));
    }

    // --- RF11: Autenticación ---
    public Empleado autenticar(String usuario, String contrasena) {
        for (int i = 0; i < numEmpleados; i++) {
            if (empleados[i].getUsuario().equals(usuario) && empleados[i].getContrasena().equals(contrasena)) {
                return empleados[i];
            }
        }
        return null;
    }

    // --- RF01: Empleados ---
    public String registrarEmpleado(Empleado emp) {
        if (numEmpleados >= empleados.length) return "Límite de empleados alcanzado.";
        for (int i = 0; i < numEmpleados; i++) {
            if (empleados[i].getDni().equals(emp.getDni())) return "Error: El DNI ya está registrado.";
            if (empleados[i].getUsuario().equalsIgnoreCase(emp.getUsuario())) return "Error: El usuario ya existe.";
        }
        empleados[numEmpleados++] = emp;
        return "OK";
    }

    public String eliminarEmpleado(int indice) {
        if (indice < 0 || indice >= numEmpleados) return "Error: Empleado no válido.";
        if (empleados[indice] instanceof Veterinario) {
            for (int i = 0; i < numCitas; i++) {
                if (citas[i].getVeterinario().getDni().equals(empleados[indice].getDni())) {
                    return "Error: No se puede eliminar un veterinario que tiene citas registradas.";
                }
            }
        }
        for (int i = indice; i < numEmpleados - 1; i++) {
            empleados[i] = empleados[i + 1];
        }
        empleados[--numEmpleados] = null;
        return "OK";
    }

    // --- RF02: Clientes ---
    public String registrarCliente(Cliente cli) {
        if (numClientes >= clientes.length) return "Límite de clientes alcanzado.";
        for (int i = 0; i < numClientes; i++) {
            if (clientes[i].getDni().equals(cli.getDni())) return "Error: Ya existe un cliente con ese DNI.";
        }
        clientes[numClientes++] = cli;
        return "OK";
    }

    public Cliente buscarClientePorDni(String dni) {
        for (int i = 0; i < numClientes; i++) {
            if (clientes[i].getDni().equals(dni)) return clientes[i];
        }
        return null;
    }

    public String eliminarCliente(int indice) {
        if (indice < 0 || indice >= numClientes) return "Error: Cliente no válido.";
        for (int i = 0; i < numMascotas; i++) {
            if (mascotas[i].getDueno() == clientes[indice]) {
                return "Error: No se puede eliminar un cliente que tiene mascotas registradas.";
            }
        }
        for (int i = indice; i < numClientes - 1; i++) {
            clientes[i] = clientes[i + 1];
        }
        clientes[--numClientes] = null;
        return "OK";
    }

    // --- RF03: Mascotas ---
    public String registrarMascota(Mascota m) {
        if (numMascotas >= mascotas.length) return "Límite de mascotas alcanzado.";
        for (int i = 0; i < numMascotas; i++) {
            if (mascotas[i].getCodigo().equalsIgnoreCase(m.getCodigo())) return "Error: Código de mascota repetido.";
        }
        mascotas[numMascotas++] = m;
        return "OK";
    }

    // --- RF04: Servicios ---
    public String registrarServicio(Servicio s) {
        if (numServicios >= servicios.length) return "Límite de servicios alcanzado.";
        for (int i = 0; i < numServicios; i++) {
            if (servicios[i].getCodigo().equalsIgnoreCase(s.getCodigo())) return "Error: Código de servicio duplicado.";
        }
        servicios[numServicios++] = s;
        return "OK";
    }

    public void eliminarServicio(int indice) {
        for (int i = indice; i < numServicios - 1; i++) {
            servicios[i] = servicios[i + 1];
        }
        servicios[--numServicios] = null;
    }

    // --- RF07: Medicamentos ---
    public String registrarMedicamento(Medicamento med) {
        if (numMedicamentos >= medicamentos.length) return "Límite de medicamentos alcanzado.";
        for (int i = 0; i < numMedicamentos; i++) {
            if (medicamentos[i].getCodigo().equalsIgnoreCase(med.getCodigo())) return "Error: Código de medicamento duplicado.";
        }
        medicamentos[numMedicamentos++] = med;
        return "OK";
    }

    public String eliminarMedicamento(int indice) {
        if (indice < 0 || indice >= numMedicamentos) return "Error: Medicamento no válido.";
        for (int i = indice; i < numMedicamentos - 1; i++) {
            medicamentos[i] = medicamentos[i + 1];
        }
        medicamentos[--numMedicamentos] = null;
        return "OK";
    }

    // --- RF05: Citas ---
    public String registrarCita(Mascota mascota, Veterinario vet, String fecha, int hora, Servicio servicio) {
        if (mascota == null) return "Error: La mascota debe estar registrada.";
        if (vet == null) return "Error: Debe seleccionar un veterinario.";
        if (servicio == null) return "Error: Debe seleccionar un servicio.";

        LocalDate fechaCita;
        try {
            fechaCita = LocalDate.parse(fecha);
        } catch (Exception e) {
            return "Error: Fecha inválida. Use el formato YYYY-MM-DD (ej. 2026-12-01).";
        }
        if (fechaCita.isBefore(LocalDate.now())) return "Error: No se puede programar una cita en una fecha pasada.";

        // Horario de atención 08:00 a 20:00: la cita debe iniciar y terminar dentro de ese rango
        int inicio = hora * 60;
        int fin = inicio + servicio.getDuracionEstimada();
        if (hora < 8 || fin > 20 * 60) {
            return "Error: Horario fuera de atención (08:00 a 20:00). El servicio dura "
                    + servicio.getDuracionEstimada() + " min y debe terminar antes de las 20:00.";
        }
        if (numCitas >= citas.length || numAtenciones >= atenciones.length) {
            return "Error: Se alcanzó el límite de citas del sistema.";
        }

        // Validar disponibilidad y cruce de horarios (considera la duración del servicio)
        for (int i = 0; i < numCitas; i++) {
            Cita c = citas[i];
            if (c.getEstado().equals("Cancelada") || !c.getFecha().equals(fecha)) continue;
            int cIni = c.getHora() * 60;
            int cFin = cIni + c.getServicio().getDuracionEstimada();
            boolean cruce = inicio < cFin && cIni < fin;
            if (cruce && c.getVeterinario().getDni().equals(vet.getDni())) {
                return "Error: El veterinario no está disponible: se cruza con la cita #" + c.getNumeroCorrelativo()
                        + " (" + c.getHora() + ":00, " + c.getServicio().getDuracionEstimada() + " min).";
            }
            if (cruce && c.getMascota() == mascota) {
                return "Error: La mascota ya tiene la cita #" + c.getNumeroCorrelativo() + " en ese horario.";
            }
        }

        Cita nueva = new Cita(correlativoCita++, mascota, vet, fecha, hora, servicio);
        citas[numCitas++] = nueva;
        atenciones[numAtenciones++] = new AtencionVeterinaria(nueva);
        return "OK";
    }

    public AtencionVeterinaria buscarAtencionPorCita(int numeroCita) {
        for (int i = 0; i < numAtenciones; i++) {
            if (atenciones[i].getCita().getNumeroCorrelativo() == numeroCita) {
                return atenciones[i];
            }
        }
        return null;
    }

    // --- RF06, RF07, RF08, RF09: Finalizar Atención y Facturar ---
    public Comprobante finalizarYFacturar(AtencionVeterinaria atencion, String diag, String obs, String trat,
                                          Medicamento med, int cantidad, boolean esFactura, String ruc, String razonSocial) {
        String hoy = LocalDate.now().toString();

        // Validaciones en el modelo (no dependen de la GUI)
        if (atencion.getEstado().equals("Finalizada") || atencion.getEstado().equals("Cancelada")) return null;
        if (numComprobantes >= comprobantes.length) return null;
        if (med != null && cantidad > 0 && (med.estaVencido(hoy) || med.getStock() < cantidad)) return null;

        atencion.setDiagnostico(diag);
        atencion.setObservaciones(obs);
        atencion.setTratamiento(trat);

        if (med != null && cantidad > 0) {
            med.descontarStock(cantidad);
            atencion.setMedicamento(med);
            atencion.setCantidadMedicamento(cantidad);
        }

        // RF09: Incrementar atenciones finalizadas del cliente
        Cliente dueno = atencion.getCita().getMascota().getDueno();
        dueno.incrementarAtenciones();

        // RF06: Cambiar estado a Finalizada (mantiene historial)
        if (atencion.getEstado().equals("Programada")) {
            atencion.cambiarEstado("En Atención");
        }
        atencion.cambiarEstado("Finalizada");

        // RF08: Generar Boleta o Factura automáticamente
        Comprobante comp;
        if (esFactura) {
            comp = new Factura(correlativoComprobante++, atencion, hoy, ruc, razonSocial);
        } else {
            comp = new Boleta(correlativoComprobante++, atencion, hoy);
        }
        comprobantes[numComprobantes++] = comp;
        return comp;
    }

    // Getters de arreglos y contadores
    public Empleado[] getEmpleados() { return empleados; }
    public int getNumEmpleados() { return numEmpleados; }
    public Cliente[] getClientes() { return clientes; }
    public int getNumClientes() { return numClientes; }
    public Mascota[] getMascotas() { return mascotas; }
    public int getNumMascotas() { return numMascotas; }
    public Servicio[] getServicios() { return servicios; }
    public int getNumServicios() { return numServicios; }
    public Medicamento[] getMedicamentos() { return medicamentos; }
    public int getNumMedicamentos() { return numMedicamentos; }
    public Cita[] getCitas() { return citas; }
    public int getNumCitas() { return numCitas; }
    public AtencionVeterinaria[] getAtenciones() { return atenciones; }
    public int getNumAtenciones() { return numAtenciones; }
    public Comprobante[] getComprobantes() { return comprobantes; }
    public int getNumComprobantes() { return numComprobantes; }
}
