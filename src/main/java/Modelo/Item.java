package Modelo;

import Excecoes.DadoInvalidoException;

public class Item {

    private final String nome;
    private final String descricao;
    private final double preco;
    private final boolean disponivel;
    private final boolean pratoDoDia;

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
