package Modelo;


import Excecoes.DadoInvalidoException;

import java.util.ArrayList;
import java.util.List;

public class Motoboy extends Usuario implements Avaliavel{
    private final String cpf;
    private boolean disponivel;
    private double valorMinimoFrete;
    private int volumeMax = Integer.MAX_VALUE;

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

    public void definirPreferencias(double valorMinimoFrete, int volumeMaximo)throws DadoInvalidoException{
        if (valorMinimoFrete < 0 || Double.isNaN(valorMinimoFrete)){
            throw new DadoInvalidoException("Valor minimo do frete não pode ser negativo");
        }
        if (volumeMaximo <= 0 ){
            throw new DadoInvalidoException("Volume máximo deve ser maior que 0");
        }
        this.valorMinimoFrete = valorMinimoFrete;
        this.volumeMax = volumeMaximo;

    }

    public void setDisponivel(boolean disponivel) {this.disponivel = disponivel;}

    public boolean isDisponivel() {return disponivel;}
    public double getValorMinimoFrete() {return valorMinimoFrete;}
    public int getVolumeMax() {return volumeMax;}
}
