package Modelo;

import java.util.ArrayList;
import java.util.List;


public class Restaurante extends Usuario implements Avaliavel{
    private final String cnpj;
    private final List<Avaliacao> avaliacoes = new ArrayList<Avaliacao>();
    private Endereco endereco;
    private String tipoComida;
    private boolean aberto;
    private final int limitePedidos;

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

    public Restaurante(String nome, String login, String email, String senha, String cnpj, Endereco endereco, String tipoComida, boolean aberto, int limitePedidos){
        super(nome, login, email, senha);
        this.cnpj = cnpj;
        this.endereco = endereco;
        this.tipoComida = tipoComida;
        this.aberto = aberto;
        this.limitePedidos = limitePedidos;
    }

    public Endereco getEndereco() {return endereco;}
    public void setEndereco(Endereco endereco) {this.endereco = endereco;}

    public String getCnpj() {return cnpj; }

    public List<Avaliacao> getAvaliacoes() {return avaliacoes;}

    public String getTipoComida() {return tipoComida;}

    public boolean isAberto() {return aberto;}

    public int getLimitePedidos() {return limitePedidos;}

    public void setTipoComida(String tipoComida) {this.tipoComida = tipoComida;}

    public void setAberto(boolean aberto) {this.aberto = aberto;}
}
