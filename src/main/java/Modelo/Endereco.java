package Modelo;
import java.lang.Math;

public class Endereco {
    private int x;
    private int y;

    public Endereco(int x, int y) {
        this.x = x;
        this.y = y;
    }
    public double calcular_distancia(Endereco z){
        double diferenca_x = this.x - z.x;
        double diferenca_y = this.y - z.y;

        double soma_quadrado = Math.pow(diferenca_x, 2) + Math.pow(diferenca_y,2);
        return Math.sqrt(soma_quadrado);

    }

}
