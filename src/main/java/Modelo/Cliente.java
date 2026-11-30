package Modelo;

public class Cliente extends Usuario{
    private int saldo;
    private String cpf;

    public Cliente(String nome, String email, String senha, String telefone, String endereco, String cpf){
        super(nome, email, senha, telefone, endereco);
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
