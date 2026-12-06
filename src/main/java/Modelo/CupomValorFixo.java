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
