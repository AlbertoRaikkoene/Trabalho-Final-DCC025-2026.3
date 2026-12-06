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

import java.io.Serializable;

public class ItemPedido implements Serializable {
    private final Item item;
    private final double precoUnitario;
    private int quantidade;
    private static final long serialVersionUID = 1L;
    public ItemPedido(Item item, int quantidade)throws DadoInvalidoException, PedidoInvalidoException{
        if (item == null){
            throw new DadoInvalidoException("O item é obrigatório");
        }
        if (!item.isDisponivel()){
            throw new PedidoInvalidoException("O item " + item.getNome() + " não esta disponível");
        }
        this.item = item;
        this.precoUnitario = item.getPreco();
        setQuantidade(quantidade);
    }

    public Item getItem() {return item;}
    public double getPrecoUnitario() {return precoUnitario;}
    public int getQuantidade() {return quantidade;}

    public void setQuantidade(int quantidade)throws DadoInvalidoException {
        if (quantidade <= 0 ){
            throw new DadoInvalidoException("A quantidade deve ser maior que 0");
        }
        this.quantidade = quantidade;
    }

    public double calcularSubTotalItem(){
        return quantidade * precoUnitario;
    }
}
