package Modelo;

import Excecoes.SaldoInsuficienteException;

public class Cliente extends Usuario{
    private static int Contador_id = 1;
    private double saldo;
    private String cpf;

    public Cliente(String nome, String email, String login, String senha, String cpf){
        super(Contador_id++, nome, login, email, senha);
        this.cpf = cpf;
    }
    public double getSaldo() {
        return saldo;
    }

    public void Depositar(double valor){saldo = saldo + valor;}

    private boolean saldoDisponivel(double valor){
        return saldo >= valor;
    }

    public void debitar(double valor) throws SaldoInsuficienteException{
        if (saldoDisponivel(valor)){
            this.saldo -= valor;
        }
        else {
            throw new SaldoInsuficienteException("ERRO CLIENTE.DEBITAR: Saldo inferior à operação");
        }
    }
}
