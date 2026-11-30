package patitasfelices;

public class Perro extends Mascota {
    public Perro(String codigo, String nombre, String raza, String sexo,
                 String fechaNacimiento, double peso, String estado, Cliente dueno) {
        super(codigo, nombre, "Perro", raza, sexo, fechaNacimiento, peso, estado, dueno);
    }

    @Override
    public double calcularDosis(double factorBase) {
        // Perros: peso * factorBase * 1.2
        return getPeso() * factorBase * 1.2;
    }
}
