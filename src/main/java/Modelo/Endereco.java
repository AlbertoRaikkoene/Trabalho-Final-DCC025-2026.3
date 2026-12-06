package Modelo;
import java.io.Serializable;
import java.lang.Math;
/*
Nomes:
1. Alberto Raikkoene Briguenti de Sá
2. Caio Silva de Oliveira

Matrículas:
1. 202565122a
2. 202565132ab
 */
public class Endereco implements Serializable {
    private int x;
    private int y;
    private String descricao;
    private static final long serialVersionUID = 1L;
    public Endereco(int x, int y, String desc) {
        this.x = x;
        this.y = y;
        this.descricao = desc;
    }
    public int distanciaAte(Endereco z){
        return Math.abs(this.x - z.x) + Math.abs(this.y - z.y);
    }

    public int getX() {return x;}

    public int getY() {return y;}

    public String getDescricao() {return descricao;}
}
