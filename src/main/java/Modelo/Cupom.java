package Modelo;

import Excecoes.DadoInvalidoException;

import java.time.LocalDateTime;

public abstract class Cupom {
    private final String codigo;
    private final LocalDateTime validade;

    public Cupom(String codigo, LocalDateTime validade)throws DadoInvalidoException{
        if (codigo == null || codigo.isBlank()){
            throw new DadoInvalidoException("O código é obrigatório");
        }

        if (validade == null){
            throw new DadoInvalidoException("Validade é obrigatório");
        }

        this.codigo = codigo.trim().toUpperCase();
        this.validade = validade;
    }

    public String getCodigo(){return codigo;}
    public LocalDateTime getValidade(){return validade;}

    public boolean isValido(LocalDateTime data){
        return data != null && !data.isAfter(validade);
    }

    public abstract double calcularDesconto(double subtotal);
}
