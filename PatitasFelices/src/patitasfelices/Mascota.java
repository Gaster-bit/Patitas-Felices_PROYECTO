package patitasfelices;

public abstract class Mascota {
    private String codigo;
    private String nombre;
    private String especie;
    private String raza;
    private String sexo;
    private String fechaNacimiento;
    private double peso;
    private String estado;
    private Cliente dueno;

    public Mascota(String codigo, String nombre, String especie, String raza, String sexo,
                   String fechaNacimiento, double peso, String estado, Cliente dueno) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.especie = especie;
        this.raza = raza;
        this.sexo = sexo;
        this.fechaNacimiento = fechaNacimiento;
        this.peso = peso;
        this.estado = estado;
        this.dueno = dueno;
    }

    // Polimorfismo: cada especie calcula la dosis sugerida (en mg) de distinta manera
    public abstract double calcularDosis(double factorBase);

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEspecie() { return especie; }
    public void setEspecie(String especie) { this.especie = especie; }

    public String getRaza() { return raza; }
    public void setRaza(String raza) { this.raza = raza; }

    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }

    public String getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(String fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public double getPeso() { return peso; }
    public void setPeso(double peso) { this.peso = peso; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Cliente getDueno() { return dueno; }
    public void setDueno(Cliente dueno) { this.dueno = dueno; }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + especie + " | Dueño: " + dueno.getNombreCompleto() + ")";
    }
}
