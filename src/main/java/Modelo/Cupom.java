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

import java.io.Serializable;
import java.time.LocalDateTime;

public abstract class Cupom implements Serializable {
    private final String codigo;
    private final LocalDateTime validade;
    private static final long serialVersionUID = 1L;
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
