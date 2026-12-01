package Modelo;

import java.util.Map;

public abstract class Usuario {
    private static int ContadorID = 0;
    private final int ID;

    private String nome;
    private String login;
    private String email;
    private String senha;

    public Usuario(String nome, String login, String email, String senha){
        this.ID = ++ContadorID;
        this.nome = nome;
        this.login = login;
        this.email = email;
        this.senha = senha;
    }
    public int getID(){
        return ID;
    }
}
