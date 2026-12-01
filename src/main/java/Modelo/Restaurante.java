package Modelo;

import java.util.Map;

public class Restaurante extends Usuario {
    private final String cnpj;

    public Restaurante(String nome, String login, String email, String senha, String cnpj){
        super(nome, login, email, senha);
        this.cnpj = cnpj;
    }
}
