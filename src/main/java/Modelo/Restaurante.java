package Modelo;

import Excecoes.DadoInvalidoException;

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

    public Restaurante(String nome, String login, String email, String senha,
                       String cnpj, Endereco endereco, String tipoComida, boolean aberto, int limitePedidos)
            throws DadoInvalidoException {
        super(nome, login, email, senha);

        if (endereco == null){
            throw new DadoInvalidoException("Endereço é obrigatório");
        }

        if (tipoComida == null || tipoComida.isBlank()){
            throw new DadoInvalidoException("Tipo de Comida é obrigatório");
        }

        if (limitePedidos <= 0){
            throw new DadoInvalidoException("Limite de pedidos deve ser maior que zero");
        }

        this.cnpj = cnpj;
        this.endereco = endereco;
        this.tipoComida = tipoComida.trim();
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

    public void setTipoComida(String tipoComida)throws DadoInvalidoException {
        if (tipoComida == null || tipoComida.isBlank()){
            throw new DadoInvalidoException("Tipo de comida não pode ser vazia");
        }
        this.tipoComida = tipoComida.trim();
    }

    public void setAberto(boolean aberto) {this.aberto = aberto;}
}
