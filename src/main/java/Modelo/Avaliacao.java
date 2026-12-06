package Modelo;
/*
Nomes:
1. Alberto Raikkoene Briguenti de Sá
2. Caio Silva de Oliveira

Matrículas:
1. 202565122a
2. 202565132ab
 */
import Excecoes.DadoInvalidoException;

import java.io.Serializable;
import java.util.LinkedHashSet;
import java.util.List;

public class Avaliacao implements Serializable {
    private final Pedido pedido;
    private final Avaliavel avaliado;
    private final int nota;
    private static final long serialVersionUID = 1L;
    public Avaliacao(Pedido pedido, Avaliavel avaliado, int nota)throws DadoInvalidoException {
        if(1 > nota || nota > 5){
            throw new DadoInvalidoException("Nota deve estar entre 1 e 5");
        }
        this.pedido = pedido;
        this.avaliado = avaliado;
        this.nota = nota;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public Avaliavel getAvaliado() {
        return avaliado;
    }

    public int getNota() {
        return nota;
    }

    public static double calcularMedia(List<Avaliacao> avaliacoes){
        if (avaliacoes.isEmpty()){
            return 0.0;
        }
        int soma = 0;
        for (Avaliacao avaliacao : avaliacoes){
            soma += avaliacao.getNota();
        }
        return (double) soma / avaliacoes.size();
    }
}
