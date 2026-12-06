package Modelo;

import Excecoes.DadoInvalidoException;

import java.time.LocalDateTime;

public class Entrega {
    private final String codigoEntrega;
    private double gorjeta;
    private final Motoboy motoboy;
    private boolean gorjetaRegistrada;
    private LocalDateTime dataConclusao;

    public Entrega(String codigoEntrega, double gorjeta, Motoboy motoboy)throws DadoInvalidoException{
        if (codigoEntrega == null || codigoEntrega.isBlank()){
            throw new DadoInvalidoException("Código de entrega é obrigatório");
        }
        if (gorjeta < 0 || Double.isNaN(gorjeta)){
            throw new DadoInvalidoException("Gorjeta não pode ser negativa");
        }
        if (motoboy == null){
            throw new DadoInvalidoException("Motoboy é obrigatório");
        }
        this.codigoEntrega = codigoEntrega.trim();
        this.gorjeta = gorjeta;
        this.motoboy = motoboy;
    }

    public boolean confirmaCodigoEntrega(String codigoInformado){
        return codigoInformado != null && codigoInformado.trim().equalsIgnoreCase(codigoEntrega);
    }
    public void registrarGorjeta(double valor) throws DadoInvalidoException {
        if (valor <= 0){
            throw new DadoInvalidoException("Gorjeta deve ser maior que 0");
        }
        this.gorjeta = valor;
        this.gorjetaRegistrada = true;
    }

    public void registrarConclusao(LocalDateTime data){
        this.dataConclusao = data;
    }

    public String getCodigoEntrega(){return codigoEntrega;}
    public double getGorjeta(){return gorjeta;}
    public Motoboy getMotoboy(){return motoboy;}
    public boolean isGorjetaRegistrada(){return gorjetaRegistrada;}
    public LocalDateTime getDataConclusao() {return dataConclusao;}
}
