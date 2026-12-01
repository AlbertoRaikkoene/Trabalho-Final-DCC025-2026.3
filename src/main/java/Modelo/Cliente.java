package Modelo;

import java.util.Map;

public class Cliente extends Usuario{
    private static int Contador_id = 1;
    private int saldo;
    private String cpf;


    public Cliente(String nome, String email, String senha, String telefone, Endereco endereco, String cpf){
        super(Contador_id++, nome, email, senha, telefone, endereco);
        this.cpf = cpf;
    }
    public int getSaldo() {
        return saldo;
    }

    public void setSaldo(int saldo) {
        this.saldo = saldo;
    }

    public void Depositar(int valor){
        saldo = saldo + valor;
    }
}
