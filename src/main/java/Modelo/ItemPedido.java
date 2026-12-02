package Modelo;

import Excecoes.DadoInvalidoException;
import Excecoes.PedidoInvalidoException;

public class ItemPedido {
    private final Item item;
    private final double precoUnitario;
    private int quantidade;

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
