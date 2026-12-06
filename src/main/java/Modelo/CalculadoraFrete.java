package Modelo;
/*
Nomes:
1. Alberto Raikkoene Briguenti de Sá
2. Caio Silva de Oliveira

Matrículas:
1. 202565122a
2. 202565132ab
 */
public class CalculadoraFrete {
    private final static double TAXA_FIXA = 5.0;
    private final static double VALOR_KM = 1.50;

    private CalculadoraFrete(){}

    public static double calcularFrete(int distancia){
        return TAXA_FIXA + (VALOR_KM * distancia);
    }
}
