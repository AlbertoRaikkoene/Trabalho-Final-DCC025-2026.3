package Modelo;

import Excecoes.DadoInvalidoException;

import java.time.LocalDateTime;

public class Transacao {

    private final TipoTransacao tipo;
    private final double valor;
    private final LocalDateTime data;

    public Transacao(TipoTransacao tipo, double valor, LocalDateTime data)throws DadoInvalidoException{

        if (tipo == null){
            throw new DadoInvalidoException("Tipo é obrigatório");
        }

        if (valor <= 0 || Double.isNaN(valor)){
            throw new DadoInvalidoException("Valor deve ser positivo");
        }

        if (data == null){
            throw new DadoInvalidoException("Data é obrigatório");
        }

        this.tipo = tipo;
        this.valor = valor;
        this.data = data;
    }

    public TipoTransacao getTipo() {
        return tipo;
    }

    public double getValor() {
        return valor;
    }

    public LocalDateTime getData() {
        return data;
    }

    @Override
    public String toString(){
        return data + "|" + tipo + "| R$" + String.format("%.2f", valor);
    }

}


