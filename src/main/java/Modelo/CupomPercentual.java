package Modelo;

import Excecoes.DadoInvalidoException;

import java.time.LocalDateTime;

public class CupomPercentual extends Cupom{

    private final double percentual;

    public CupomPercentual(String codigo, LocalDateTime validade, double percentual)throws DadoInvalidoException{
        super(codigo, validade);
        if (100 < percentual || percentual < 0){
            throw new DadoInvalidoException("Percentual deve estar entre 0 e 100");
        }
        this.percentual = percentual;
    }

    @Override
    public double calcularDesconto(double subtotal) {
        double desconto = subtotal * percentual / 100;
        return Math.round(desconto * 100) / 100.0;
    }
}
