package Modelo;

import java.util.Map;

public class Restaurante extends Usuario {
    private static int Contador_id = 1;
    private String cnpj;

    public Restaurante(String nome, String login, String email, String senha, String cnpj){
        super(Contador_id++, nome, login, email, senha);
        this.cnpj = cnpj;
    }
}
