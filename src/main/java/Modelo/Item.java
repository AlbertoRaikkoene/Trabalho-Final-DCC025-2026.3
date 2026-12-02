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

    @Override
    public String toString(){
        return nome + " R$" + String.format("%.2f", preco);
    }
}
