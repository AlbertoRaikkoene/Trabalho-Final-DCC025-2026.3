package Modelo;

public abstract class Usuario {
    private static int ContadorId = 1;
    private final int ID;

    private String nome;
    private int CPF;
    private String email;
    private String senha;
    public int telefone;
    private String endereco;

    public Usuario(String nome, String email, String senha, String telefone, String endereco){
        this.ID = ContadorId++;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.telefone = telefone;
        this.endereco = endereco;
    }
    public getID(){
        return ID;
    }
}
