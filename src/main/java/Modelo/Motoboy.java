package Modelo;


import java.util.Map;

public class Motoboy extends Usuario{
    private static int Contador_id = 1;
    private String cpf;


    public Motoboy(String nome, String email, String senha, String telefone, Endereco endereco, String cpf){
        super(Contador_id++, nome, email, senha, telefone, endereco);
        this.cpf = cpf;
    }
}
