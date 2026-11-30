package patitasfelices;

public class Gato extends Mascota {
    public Gato(String codigo, String nombre, String raza, String sexo,
                String fechaNacimiento, double peso, String estado, Cliente dueno) {
        super(codigo, nombre, "Gato", raza, sexo, fechaNacimiento, peso, estado, dueno);
    }

    @Override
    public double calcularDosis(double factorBase) {
        // Gatos: peso * factorBase * 0.8
        return getPeso() * factorBase * 0.8;
    }
}
