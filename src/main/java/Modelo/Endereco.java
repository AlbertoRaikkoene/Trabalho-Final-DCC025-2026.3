package Modelo;
import java.lang.Math;

public class Endereco {
    private int x;
    private int y;
    private String descricao;

    public Endereco(int x, int y, String desc) {
        this.x = x;
        this.y = y;
        this.descricao = desc;
    }
    public int distanciaAte(Endereco z){
        return Math.abs(this.x - z.x) + Math.abs(this.y - z.y);
    }

}
