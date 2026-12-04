package Modelo;

import Excecoes.DadoInvalidoException;

import java.time.LocalDateTime;

public class CupomValorFixo extends Cupom{
    private final double valor;

    public CupomValorFixo(String codigo, LocalDateTime validade, double valor)throws DadoInvalidoException {
        super(codigo, validade);
        if (valor <= 0 || Double.isNaN(valor)){
            throw new DadoInvalidoException("Valor deve ser maior do que zero");
        }
        this.valor = valor;
    }

    @Override
    public double calcularDesconto(double subtotal) {
        return Math.min(valor, subtotal);
    }
}
