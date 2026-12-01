package Modelo;

import java.util.Map;

public class Restaurante extends Usuario {
    private static int Contador_id = 1;
    private String cpf;

    public Restaurante(String nome, String email, String senha, String telefone, Endereco endereco, String cnpj){
        super(Contador_id++, nome, email, senha, telefone, endereco);
        this.cpf = cpf;
    }
}
