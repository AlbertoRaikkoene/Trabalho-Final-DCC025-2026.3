package Modelo;


import java.util.Map;

public class Motoboy extends Usuario{
    private static int Contador_id = 1;
    private String cpf;


    public Motoboy(String nome, String login, String email, String senha, String cpf){
        super(Contador_id++, nome, login, email, senha);
        this.cpf = cpf;
    }
}
