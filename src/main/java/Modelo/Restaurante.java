package Modelo;

import java.util.ArrayList;
import java.util.List;


public class Restaurante extends Usuario implements Avaliavel{
    private final String cnpj;

    private final List<Avaliacao> avaliacoes = new ArrayList<Avaliacao>();

    @Override
    public void receberAvaliacao(Avaliacao avaliacao){
        avaliacoes.add(avaliacao);
    }

    @Override
    public double getMediaAvaliacoes() {
        return Avaliacao.calcularMedia(avaliacoes);
    }

    public Restaurante(String nome, String login, String email, String senha, String cnpj){
        super(nome, login, email, senha);
        this.cnpj = cnpj;
    }
}
