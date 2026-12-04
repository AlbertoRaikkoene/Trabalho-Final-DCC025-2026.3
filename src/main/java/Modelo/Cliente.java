package Modelo;

import Excecoes.SaldoInsuficienteException;

public class Cliente extends Usuario{
    private double saldo;
    private final String cpf;
    private Endereco endereco;

    public Cliente(String nome, String login, String email, String senha, String cpf, Endereco endereco){
        super(nome, login, email, senha);
        this.cpf = cpf;
        this.endereco = endereco;
    }

    @Override
    public String getTipoUsuario(){
        return "Cliente";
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

    public Endereco getEndereco() { return endereco; }
    public void setEndereco(Endereco endereco) { this.endereco = endereco; }
    public double getSaldo() {
        return saldo;
    }
}
