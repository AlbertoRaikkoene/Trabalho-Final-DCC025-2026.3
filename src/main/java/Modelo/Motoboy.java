package Modelo;


import java.util.Map;

public class Motoboy extends Usuario{
    private final String cpf;


    public Motoboy(String nome, String login, String email, String senha, String cpf){
        super(nome, login, email, senha);
        this.cpf = cpf;
    }
}
