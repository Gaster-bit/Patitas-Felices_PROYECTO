package patitasfelices;

public class Ave extends Mascota {
    public Ave(String codigo, String nombre, String raza, String sexo,
               String fechaNacimiento, double peso, String estado, Cliente dueno) {
        super(codigo, nombre, "Ave", raza, sexo, fechaNacimiento, peso, estado, dueno);
    }

    @Override
    public double calcularDosis(double factorBase) {
        // Aves: peso * factorBase * 0.3
        return getPeso() * factorBase * 0.3;
    }
}
