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

import java.io.Serializable;

public class Item implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nome;
    private String descricao;
    private double preco;
    private boolean disponivel;
    private boolean pratoDoDia;

    public Item(String nome, String descricao, double preco,
                boolean disponivel, boolean pratoDoDia)throws DadoInvalidoException {
        setNome(nome);
        setDescricao(descricao);
        setPreco(preco);
        setDisponivel(disponivel);
        setPratoDoDia(pratoDoDia);
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getPreco() {
        return preco;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public boolean isPratoDoDia() {
        return pratoDoDia;
    }

    public void setNome(String nome)throws DadoInvalidoException{
        if (nome.isEmpty() || (nome.trim()).length() < 2){
            throw new DadoInvalidoException("Nome deve conter pelo menos 2 caracteres");
        }
        this.nome = nome;
    }

    public void setDescricao(String descricao)throws DadoInvalidoException {
        if (descricao.isEmpty()){
            throw new DadoInvalidoException("A descrição do item é obrigatória");
        }
        this.descricao = descricao;
    }

    public void setPreco(double preco)throws DadoInvalidoException {
        if (preco <= 0.0d){
            throw new DadoInvalidoException("Preço deve maior que R$0.0");
        }
        this.preco = preco;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    public void setPratoDoDia(boolean pratoDoDia) {
        this.pratoDoDia = pratoDoDia;
    }

    public void atualizar(String nome, String descricao, double preco) throws DadoInvalidoException {
        String nomeAnterior = this.nome;
        String descricaoAnterior = this.descricao;
        double precoAnterior = this.preco;
        try {
            setNome(nome);
            setDescricao(descricao);
            setPreco(preco);
        } catch (DadoInvalidoException e) {
            this.nome = nomeAnterior;
            this.descricao = descricaoAnterior;
            this.preco = precoAnterior;
            throw e;
        }
    }

    @Override
    public String toString(){
        return nome + " R$" + String.format("%.2f", preco);
    }
}
