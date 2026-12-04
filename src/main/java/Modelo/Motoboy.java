package Modelo;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Motoboy extends Usuario implements Avaliavel{
    private final String cpf;

    private final List<Avaliacao> avaliacoes = new ArrayList<Avaliacao>();

    @Override
    public void receberAvaliacao(Avaliacao avaliacao){
        avaliacoes.add(avaliacao);
    }

    @Override
    public double getMediaAvaliacoes() {
        return Avaliacao.calcularMedia(avaliacoes);
    }

    @Override
    public String getTipoUsuario() {
        return "Motoboy";
    }

    public Motoboy(String nome, String login, String email, String senha, String cpf){
        super(nome, login, email, senha);
        this.cpf = cpf;
    }
}
