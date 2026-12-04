package Modelo;

import java.util.ArrayList;
import java.util.List;


public class Restaurante extends Usuario implements Avaliavel{
    private final String cnpj;
    private final List<Avaliacao> avaliacoes = new ArrayList<Avaliacao>();
    private Endereco endereco;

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
        return "Restaurante";
    }

    public Restaurante(String nome, String login, String email, String senha, String cnpj, Endereco endereco){
        super(nome, login, email, senha);
        this.cnpj = cnpj;
        this.endereco = endereco;
    }

    public Endereco getEndereco() {return endereco; }
    public void setEndereco(Endereco endereco) {this.endereco = endereco; }
}
