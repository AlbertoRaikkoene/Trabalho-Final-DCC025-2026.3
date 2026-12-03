package Modelo;

import Excecoes.SituacaoInvalidaException;

import java.util.ArrayList;
import java.util.List;

public class Pedido {
    public int codigo;
    public SituacaoPedido situacao;
    private double subtotal;
    double valorDesconto;
    private double valorFrete;
    private double valorTotal;

    private Cliente cliente;
    private Restaurante restaurante;
    private List<ItemPedido> itens;

    public Pedido(int codigo, Cliente cliente, Restaurante restaurante){
        this.codigo = codigo;
        this.cliente = cliente;
        this.restaurante = restaurante;
        this.situacao = SituacaoPedido.AGUARDANDO_ACEITE;
        this.itens = new ArrayList<>();

        int distancia = this.restaurante.getEndereco().distanciaAte(this.cliente.getEndereco());
        CalculadoraFrete calculadora = new CalculadoraFrete();
        this.valorFrete = calculadora.calcularFrete(distancia);

    }

    public void avancarSituacao(SituacaoPedido nova) throws SituacaoInvalidaException{
        if(this.situacao.podeIrPara(nova) == false){
            throw new SituacaoInvalidaException(
                    "Não é possível alterar a situação de " + this.situacao + " para " + nova);
        }
        this.situacao = nova;
    }
    public int calcularVolume(){
        int volume = 0;
        for (ItemPedido ip : this.itens){
            volume += ip.getQuantidade();
        }
        return volume;
    }
    public double calcularSubTotal(){
        double soma = 0;
        for(ItemPedido ip : this.itens){
            soma += ip.calcularSubTotalItem();
        }
        this.subtotal = soma;
        return this.subtotal;
    }
    public void atualizarValorTotal(){
        this.valorTotal = calcularSubTotal() - this.valorDesconto + this.valorFrete;
    }

    public void setValorFrete(double valorFrete) {
        this.valorFrete = valorFrete;
    }

    public double getValorFrete() {
        return valorFrete;
    }
}
