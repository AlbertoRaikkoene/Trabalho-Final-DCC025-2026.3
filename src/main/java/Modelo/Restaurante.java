package Modelo;

public class Restaurante extends Usuario {
    private static int Contador_id = 1;
    private String cpf;

    public Restaurante(int id, String nome, String email, String senha, String telefone, String endereco, String cpf){
        super(Contador_id++, nome, email, senha, telefone, endereco);
        this.cpf = cpf;
    }
}
