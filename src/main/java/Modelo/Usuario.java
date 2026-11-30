package Modelo;

public abstract class Usuario {
    private final int ID;

    private String nome;
    private int CPF;
    private String email;
    private String senha;
    public String telefone;
    private String endereco;

    public Usuario(int id, String nome, String email, String senha, String telefone, String endereco){
        this.ID = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.telefone = telefone;
        this.endereco = endereco;
    }
    public int getID(){
        return ID;
    }
}
