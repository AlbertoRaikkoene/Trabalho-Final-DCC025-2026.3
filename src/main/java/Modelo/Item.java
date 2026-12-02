package Modelo;

import Excecoes.DadoInvalidoException;

public class Item {

    private String nome;
    private String descricao;
    private double preco;
    private boolean disponivel;
    private boolean pratoDoDia;

    public Item(String nome, String descricao, double preco,
                boolean disponivel, boolean pratoDoDia)throws DadoInvalidoException {
        if (preco <= 0.0d){
            throw new DadoInvalidoException("Preço deve maior que R$0.0");
        }
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.disponivel = disponivel;
        this.pratoDoDia = pratoDoDia;
    }
}
