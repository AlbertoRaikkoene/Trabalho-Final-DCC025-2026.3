package Modelo;
/*
Nomes:
1. Alberto Raikkoene Briguenti de Sá
2. Caio Silva de Oliveira

Matrículas:
1. 202565122a
2. 202565132ab
 */
import Excecoes.DadoInvalidoException;
import Excecoes.SaldoInsuficienteException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Cliente extends Usuario{
    private double saldo;
    private final String cpf;
    private Endereco endereco;
    private final List<Transacao> transacoes = new ArrayList<Transacao>();
    private static final long serialVersionUID = 1L;
    public Cliente(String nome, String login, String email, String senha, String cpf, Endereco endereco) throws DadoInvalidoException {
        super(nome, login, email, senha);
        if(!ValidadorDocumentos.validarCPF(cpf)){
            throw new DadoInvalidoException("CPF inválido");
        }
        this.cpf = ValidadorDocumentos.somenteDigitos(cpf);
        this.endereco = endereco;
    }

    @Override
    public String getTipoUsuario(){
        return "Cliente";
    }

    public void addCredito(double valor) throws DadoInvalidoException {
        Transacao t = new Transacao(TipoTransacao.RECARGA, valor, LocalDateTime.now());  // valida antes
        saldo += valor;
        transacoes.add(t);
    }

    void creditar(double valor) throws DadoInvalidoException {
        Transacao t = new Transacao(TipoTransacao.ESTORNO, valor, LocalDateTime.now());
        saldo += valor;
        transacoes.add(t);
    }

    private boolean saldoDisponivel(double valor){
        return saldo >= valor;
    }

    public void debitar(double valor) throws SaldoInsuficienteException, DadoInvalidoException {
        debitar(TipoTransacao.DEBITO_PEDIDO, valor);
    }

    public void pagarGorjeta(double valor) throws SaldoInsuficienteException, DadoInvalidoException {
        debitar(TipoTransacao.GORJETA, valor);
    }

    private void debitar(TipoTransacao tipo, double valor) throws SaldoInsuficienteException, DadoInvalidoException{
        Transacao t = new Transacao(tipo, valor, LocalDateTime.now());
        if (!saldoDisponivel(valor)){
            throw new SaldoInsuficienteException("Saldo inferior à operação");
        }
        this.saldo -= valor;
        transacoes.add(t);
    }

    public Endereco getEndereco() { return endereco; }
    public void setEndereco(Endereco endereco) { this.endereco = endereco; }
    public double getSaldo() {return saldo;}
    public String getCpf(){return cpf;}
    public List<Transacao> getTransacoes(){return Collections.unmodifiableList(transacoes);}
}
