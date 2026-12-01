package Modelo;

import java.util.Map;

public abstract class Usuario {
    private final int ID;

    private String nome;
    private int CPF;
    private String email;
    private String senha;
    public String telefone;
    private Endereco Endereco;

    public Usuario(int id, String nome, String email, String senha, String telefone, Endereco endereco){
        this.ID = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.telefone = telefone;
        this.Endereco = endereco;
    }
    public int getID(){
        return ID;
    }
}
