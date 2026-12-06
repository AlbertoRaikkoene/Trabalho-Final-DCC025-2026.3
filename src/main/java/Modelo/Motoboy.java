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
import Excecoes.PedidoInvalidoException;
import Excecoes.SituacaoInvalidaException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Motoboy extends Usuario implements Avaliavel{
    private final String cpf;
    private boolean disponivel;
    private double valorMinimoFrete;
    private int volumeMax = Integer.MAX_VALUE;
    private final List<Avaliacao> avaliacoes = new ArrayList<Avaliacao>();
    private final List<Pedido> entregas = new ArrayList<Pedido>();
    private static final long serialVersionUID = 1L;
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

    public Motoboy(String nome, String login, String email, String senha, String cpf) throws DadoInvalidoException {
        super(nome, login, email, senha);
        if (!ValidadorDocumentos.validarCPF(cpf)){
            throw new DadoInvalidoException("CPF inválido");
        }
        this.cpf = ValidadorDocumentos.somenteDigitos(cpf);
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

    public Entrega assumirEntrega(Pedido pedido)
            throws PedidoInvalidoException, SituacaoInvalidaException, DadoInvalidoException {
        if (pedido == null){
            throw new PedidoInvalidoException("Pedido é obrigatório");
        }
        if (!disponivel){
            throw new PedidoInvalidoException("Motoboy não está disponível no momento");
        }
        if (pedido.getValorFrete() < valorMinimoFrete){
            throw new PedidoInvalidoException("O frete esta abaixo do minimo");
        }
        if (pedido.calcularVolume() > volumeMax){
            throw new PedidoInvalidoException("Volume acima do limite aceito");
        }
        Entrega entrega = pedido.iniciarEntrega(this);
        entregas.add(pedido);
        return entrega;
    }

    public double calcularGanhos(LocalDateTime dia){
        double total = 0.0;
        for (Pedido p : entregas){
            Entrega e = p.getEntrega();
            if (p.getSituacao() == SituacaoPedido.ENTREGUE
                    && e.getDataConclusao().toLocalDate().equals(dia)) {
                total += p.getValorFrete() + e.getGorjeta();
            }
        }
        return total;
    }

    public void setDisponivel(boolean disponivel) {this.disponivel = disponivel;}

    public boolean isDisponivel() {return disponivel;}
    public double getValorMinimoFrete() {return valorMinimoFrete;}
    public int getVolumeMax() {return volumeMax;}
    public List<Pedido> getEntregas() {return Collections.unmodifiableList(entregas);}
}
