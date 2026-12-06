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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Secao implements Serializable {
    private String nome;
    private final List<Item> itens = new ArrayList<Item>();
    private static final long serialVersionUID = 1L;
    public Secao(String nome)throws DadoInvalidoException{
        setNome(nome);
    }

    public String getNome() {return nome;}

    public void setNome(String nome)throws DadoInvalidoException {
        if (nome.isEmpty() || nome.trim().length() < 2){
            throw new DadoInvalidoException("Seção deve ter pelo menos 2 caracteres");
        }
        this.nome = nome.trim();
    }

    public List<Item> getItens() {return Collections.unmodifiableList(itens);}

    public void addItem(Item item)throws DadoInvalidoException{
        if (item == null){
            throw new DadoInvalidoException("Item é obrigatório");
        }
        if (itens.contains(item)){
            throw new DadoInvalidoException("O item já esta nesta seção");
        }
        this.itens.add(item);
    }

    public void removerItem(Item item)throws DadoInvalidoException{
        if (!itens.contains(item)){
            throw new DadoInvalidoException("O item não pertence a esta seção");
        }
        itens.remove(item);
    }
}
